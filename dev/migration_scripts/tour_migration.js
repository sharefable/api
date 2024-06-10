const mysql = require('mysql');
// const fs = require('fs');
const awsS3 = require('@aws-sdk/client-s3');
const {CopyObjectCommand} = require("@aws-sdk/client-s3");
const stagingS3 = new awsS3.S3Client({region: 'ap-south-1'});
const prodS3 = new awsS3.S3Client({region: 'us-east-2'});
const deepcopy = require('deepcopy');

const stagingDbConfig = {
    host: '',
    user: '',
    password: '',
    database: '',
};

const prodDbConfig = {
    host: '',
    user: '',
    password: '',
    database: '',
    port: ''
};

const STAGING_BUCKET = 'fable-tour-app-gamma';
const PROD_BUCKET = 'origin-scdna';

const SOURCE_S3_SCREEN_PATH = 'root/srn';
const SOURCE_S3_TOUR_PATH = 'root/tour';
const SOURCE_S3_PROXY_ASSET_PATH = 'root/proxy_asset';
const SOURCE_S3_CMN_ASSET_PATH = 'root/cmn';

const DEST_S3_SCREEN_PATH = 'root/srn';
const DEST_S3_TOUR_PATH = 'root/tour';
const DEST_S3_PROXY_ASSET_PATH = 'root/proxy_asset';
const DEST_S3_CMN_ASSET_PATH = 'root/cmn';

const BELONGS_TO_ORG = 2;
const CREATED_BY = 2;

async function connectToDatabase(dbConfig) {
    const connection = mysql.createConnection(dbConfig);

    return new Promise((resolve, reject) => {
        connection.connect((err) => {
            if (err) {
                console.error('Error connecting to MySQL database:', err);
                reject(err);
                return;
            }
            console.log('Connected to MySQL database!', dbConfig);
            resolve(connection);
        });
    });
}

(async function startMigration() {
    console.log("-----------Starting Migration-------------")
    const stagingDbConn = await connectToDatabase(stagingDbConfig);
    const prodDbConn = await connectToDatabase(prodDbConfig);
    const tourRid = '20230428_ats-fable-vvw2phty9l435aff'; // info: [1] tour r_id
    await migrateTour(tourRid, stagingDbConn, prodDbConn);
    console.log("-----------Migration Completed-------------")
})();

async function migrateTour(tourRid, stagingDbConn, prodDbConn) {
    const tourEntry = await runQuery(stagingDbConn, `SELECT *
                                                     FROM tour
                                                     WHERE rid = '${tourRid}'`);
    console.log('received tour from staging');
    const tour = tourEntry[0];


    const insertTour = await runQuery(prodDbConn, `INSERT INTO tour (rid, asset_prefix_hash, created_at, updated_at,
                                                                     display_name, created_by, description,
                                                                     belongs_to_org, last_published_date, onboarding,
                                                                     in_progress, published_version, site, responsive,
                                                                     responsive2, settings, deleted)
                                                   VALUES ('${tour.rid}', '${tour.asset_prefix_hash}', NOW(),
                                                           NOW(), '${tour.display_name}', ${CREATED_BY},
                                                           '${tour.description}', ${BELONGS_TO_ORG}, null,
                                                           ${tour.onboarding}, ${tour.in_progress}, 0,
                                                           '${JSON.stringify(tour.site)}', ${tour.responsive},
                                                           '${tour.responsive2}',
                                                           ${JSON.stringify(tour.settings)}, ${tour.deleted})`);
    console.log('migrated tour from staging to prod');

    const insertedTourInfo = await runQuery(prodDbConn, `SELECT *
                                                         FROM tour
                                                         WHERE id = ${insertTour.insertId}`);

    const tourScreens = await runQuery(stagingDbConn, `SELECT screen_id
                                                       FROM screens_tours_join
                                                       WHERE tour_id = ${tour.id}`);

    console.log('received', tourScreens.length, 'screens for tour from staging');
    const idxm = new Map();
    let count = 0;
    for (const screen of tourScreens) {
        const tourScreen = await runQuery(stagingDbConn, `SELECT *
                                                          FROM screen
                                                          WHERE id = ${screen.screen_id}`);

        count++;
        console.log(`${count}/${tourScreens.length} received from staging`);
        let parentScreenId = 0;
        if (tourScreen[0].parent_screen_id > 0) {
            const parentScreen = await runQuery(stagingDbConn, `SELECT *
                                                                FROM screen
                                                                WHERE id = ${tourScreen[0].parent_screen_id}`);

            console.log(`Parent screen is retrieved from staging`);
            const insertParentScreen = await runQuery(prodDbConn, `INSERT INTO screen (rid, asset_prefix_hash,
                                                                                       created_at, updated_at,
                                                                                       display_name, created_by,
                                                                                       thumbnail, parent_screen_id,
                                                                                       belongs_to_org, url, icon,
                                                                                       responsive, type)
                                                                   VALUES ('${parentScreen[0].rid}',
                                                                           '${parentScreen[0].asset_prefix_hash}',
                                                                           NOW(),
                                                                           NOW(),
                                                                           '${parentScreen[0].display_name}',
                                                                           ${CREATED_BY},
                                                                           '${parentScreen[0].thumbnail}',
                                                                           '${parentScreen[0].parent_screen_id}',
                                                                           ${BELONGS_TO_ORG},
                                                                           '${parentScreen[0].url}',
                                                                           '${parentScreen[0].icon}',
                                                                           ${parentScreen[0].responsive},
                                                                           ${parentScreen[0].type})`);
            console.log(`Parent screen migrated to prod`);
            parentScreenId = insertParentScreen.insertId;
        }

        const insertScreen = await runQuery(prodDbConn, `INSERT INTO screen (rid, asset_prefix_hash,
                                                                             created_at, updated_at,
                                                                             display_name, created_by,
                                                                             thumbnail, parent_screen_id,
                                                                             belongs_to_org, url, icon,
                                                                             responsive, type)
                                                         VALUES ('${tourScreen[0].rid}',
                                                                 '${tourScreen[0].asset_prefix_hash}',
                                                                 NOW(), NOW(),
                                                                 '${tourScreen[0].display_name}', ${CREATED_BY},
                                                                 '${tourScreen[0].thumbnail}',
                                                                 ${parentScreenId},
                                                                 ${BELONGS_TO_ORG}, '${tourScreen[0].url}',
                                                                 '${tourScreen[0].icon}',
                                                                 ${tourScreen[0].responsive}, ${tourScreen[0].type})`);
        console.log(`${count}/${tourScreens.length} received migrated to prod`);

        idxm.set(tourScreen[0].id, insertScreen.insertId);

        await runQuery(prodDbConn, `INSERT INTO screens_tours_join (tour_id, screen_id)
                                    VALUES (${insertTour.insertId}, ${insertScreen.insertId})`);
        //await copyThumbnail(tourScreen[0].thumbnail);
        await copyAssetsToProd(`${SOURCE_S3_CMN_ASSET_PATH}/${tourScreen[0].thumbnail}`, `${DEST_S3_CMN_ASSET_PATH}/${tourScreen[0].thumbnail}`);

        const indexData = await getDataFromS3File(STAGING_BUCKET, `${SOURCE_S3_SCREEN_PATH}/${tourScreen[0].asset_prefix_hash}/index.json`);
        const editsData = await getDataFromS3File(STAGING_BUCKET, `${SOURCE_S3_SCREEN_PATH}/${tourScreen[0].asset_prefix_hash}/edits.json`);

        // fs.writeFileSync(`prod/srn/edits.json`, editsData);

        await putObject(editsData, `${DEST_S3_SCREEN_PATH}/${tourScreen[0].asset_prefix_hash}/edits.json`, 'max-age=0');
        console.log(`${count}/${tourScreens.length} migrated edit file to prod`);

        const stagingProxyUris = gatherProxyAssets(indexData);
        let screenIndexData = indexData;
        if (stagingProxyUris !== null && stagingProxyUris.length > 0) {
            const proxyMap = await insertProxyAssetToProd(stagingProxyUris, stagingDbConn, prodDbConn);
            await modifyCssContentOfProxyAssets(proxyMap);
            screenIndexData = await replaceScreenIndexProxyAssets(indexData, proxyMap);
        }
        console.log(`${count}/${tourScreens.length} proxied asset`);

        // fs.writeFileSync(`prod/srn/${tourScreen[0].asset_prefix_hash}_index.json`, screenIndexData);

        await putObject(screenIndexData, `${DEST_S3_SCREEN_PATH}/${tourScreen[0].asset_prefix_hash}/index.json`, 'max-age=2592000, stale-while-revalidate=60');
        console.log(`${count}/${tourScreens.length} migrated to prod`);
    }
    console.log('all screens migrated to prod');

    const loader = await getDataFromS3File(STAGING_BUCKET, `${SOURCE_S3_TOUR_PATH}/${tour.asset_prefix_hash}/loader.json`);
    const data = await getDataFromS3File(STAGING_BUCKET, `${SOURCE_S3_TOUR_PATH}/${tour.asset_prefix_hash}/index.json`);

    const tourData = idxmMapping(idxm, JSON.parse(data));

    // fs.writeFileSync(`prod/tour/${insertedTourInfo[0].asset_prefix_hash}_index.json`, JSON.stringify(tourData, null, 2));
    // fs.writeFileSync(`prod/tour/${insertedTourInfo[0].asset_prefix_hash}_loader.json`, loader);

    await putObject(JSON.stringify(tourData), `${DEST_S3_TOUR_PATH}/${insertedTourInfo[0].asset_prefix_hash}/index.json`, 'max-age=0');
    await putObject(loader, `${DEST_S3_TOUR_PATH}/${insertedTourInfo[0].asset_prefix_hash}/loader.json`, 'max-age=0');
}

async function putObject(screenIndex, dest, cachecontrol) {
    await stagingS3.send(new awsS3.PutObjectCommand({
        Bucket: 'fable-tour-app-gamma',
        Key: dest,
        Body: screenIndex,
        ContentType: 'application/json',
        CacheControl: cachecontrol // 'max-age=2592000, stale-while-revalidate=60'
    }));
}

async function modifyCssContentOfProxyAssets(proxyMap) {
    console.log("Called.................");
    for (const [key, value] of proxyMap) {
        const proxy = proxyMap.get(key);
        if (proxy[0].full_origin_url.includes('.css')) {
            console.log("Contains css file....", proxy[0].full_origin_url, ">>>>>>", proxy[0].proxy_uri);
            let data = await getDataFromS3File(PROD_BUCKET, `${SOURCE_S3_PROXY_ASSET_PATH}/${proxy[0].proxy_uri}`, `staging/proxy_asset/${value[0].proxy_uri}`);
            const proxyUris = gatherProxyAssets(data);

            if (proxyUris === null || proxyUris.length <= 0) {
                console.log("was null so breaked");
                continue;
            }
            let prodProxyAsset = null;

            for (const uri of proxyUris) {
                console.log(`proxyUris...................${uri}`, proxyMap.has(uri))
                if (proxyMap.has(uri)) {
                    prodProxyAsset = proxyMap.get(uri);
                    console.log(prodProxyAsset[0]);
                    console.log("URI....................", uri);
                    const regex = new RegExp(`https:\/\/fable-tour-app-gamma\.s3\.ap-south-1\.amazonaws\.com\/root\/proxy_asset\/${prodProxyAsset[0].proxy_uri}`, 'g');
                    console.log("Replacing");
                    data = data.replace(regex, `https://scdna.sharefable.com/root/proxy_asset/${prodProxyAsset[0].proxy_uri}`);
                    console.log("Replaced");

                    // fs.writeFileSync(`prod/proxy_asset/${prodProxyAsset[0].proxy_uri}`, data);
                }
            }
            if (prodProxyAsset !== null) {
                console.log("data contains root", data.includes("root/"));
                console.log("Replaced dataaaaa is being written");
                // fs.writeFileSync(`prod/proxy_asset/${proxy[0].proxy_uri}`, data);
                await putObject(data, `${DEST_S3_PROXY_ASSET_PATH}/${proxy[0].proxy_uri}`, undefined)
                console.log("Replaced dataaaaa is donee");
            }
        }
    }
}

function idxmMapping(idxms, tourDataFile) {
    const idxm = Object.fromEntries(idxms);
    const newEntities = {};
    for (const [screenId, entity] of Object.entries(tourDataFile.entities)) {
        if (screenId in idxm) {
            const newEntity = deepcopy(entity);
            const newScreenId = idxm[screenId];

            if (newEntity.type === 'screen') {
                for (const ann of Object.values(newEntity.annotations)) {
                    for (const btn of ann.buttons) {
                        if (btn.hotspot && btn.hotspot.actionType === 'navigate') {
                            const actionValueSplit = btn.hotspot.actionValue.split('/');
                            if (actionValueSplit[0] in idxm) {
                                actionValueSplit[0] = idxm[actionValueSplit[0]];
                                btn.hotspot.actionValue = actionValueSplit.join('/');
                            }
                        }
                    }
                }
            }

            newEntity.ref = newScreenId;
            newEntities[newScreenId] = newEntity;
        } else {
            newEntities[screenId] = entity;
        }
    }
    tourDataFile.entities = newEntities;

    if (tourDataFile.opts?.main) {
        const mainSplit = tourDataFile.opts.main.split('/');
        if (mainSplit[0] in idxm) {
            mainSplit[0] = idxm[mainSplit[0]];
            tourDataFile.opts.main = mainSplit.join('/');
        }
    }

    if (tourDataFile.journey?.flows.length > 0) {
        tourDataFile.journey.flows.forEach(flow => {
            const mainSplit = flow.main.split('/');
            if (mainSplit[0] in idxm) {
                mainSplit[0] = idxm[mainSplit[0]];
                flow.main = mainSplit.join('/');
            }
        });
    }
    return tourDataFile;
}

async function replaceScreenIndexProxyAssets(stagingScreenIndex, proxyMap) {

    let screenIndex = stagingScreenIndex;
    let path = '';
    for (const [key, value] of proxyMap) {
        path = value[0].proxy_uri;
        const regex = new RegExp(`https:\/\/fable-tour-app-gamma\.s3\.ap-south-1\.amazonaws\.com\/root\/proxy_asset\/${key}`, 'g');

        screenIndex = screenIndex.replace(regex, `https://scdna.sharefable.com/root/proxy_asset/${value[0].proxy_uri}`);
    }
    return screenIndex;
}

async function getDataFromS3File(bucketName, path) {
    const {Body: body0} = await stagingS3.send(new awsS3.GetObjectCommand({
        Bucket: bucketName,
        Key: path,
    }));

    const chunks = [];
    const nBody = body0;
    for await (const bodyChunk of nBody) {
        chunks.push(Buffer.from(bodyChunk));
    }
    const contentStr = Buffer.concat(chunks).toString('utf-8');
    // fs.writeFileSync(dest, contentStr);
    return contentStr;
}

function gatherProxyAssets(data) {
    const proxyUris = [];
    const proxyAsset = data;
    const regex = /https:\/\/fable-tour-app-gamma\.s3\.ap-south-1\.amazonaws\.com\/root\/proxy_asset\/[^\s"]*/g;
    const matches = proxyAsset.match(regex);
    if (matches === null) return proxyUris;

    for (const ms of matches) {
        const assetUrl = ms.replace(/[^a-zA-Z0-9]+$/, '');
        const parsedUrl = new URL(assetUrl);
        const pathname = parsedUrl.pathname;

        const segments = pathname.split('/');
        const proxyUri = segments.pop() || segments.pop();
        proxyUris.push(proxyUri);
    }

    return proxyUris;
}

async function insertProxyAssetToProd(proxyUris, stagingConn, prodConn) {
    let proxyMap = new Map();

    for (const proxyUri of proxyUris) {
        const proxyAssetStaging = await runQuery(stagingConn, `SELECT *
                                                               FROM asset_proxy
                                                               WHERE proxy_uri = '${proxyUri}'`);
        if (proxyAssetStaging.length <= 0) {
            console.warn(`WARN proxy assset is found in staging for ${proxyUri}`)
            continue;
        }

        const ifExists = await runQuery(prodConn, `SELECT *
                                                   FROM asset_proxy
                                                   WHERE full_origin_url = '${proxyAssetStaging[0].full_origin_url}'`);
        let proxyAssetProd;
        if (ifExists.length <= 0) {
            const insertQuery = `INSERT INTO asset_proxy (created_at, updated_at, rid, full_origin_url, proxy_uri, http_status)
                                 VALUES (NOW(),
                                         NOW(),
                                         '${proxyAssetStaging[0].rid}',
                                         '${proxyAssetStaging[0].full_origin_url}', '${proxyAssetStaging[0].proxy_uri}',
                                         ${proxyAssetStaging[0].http_status})`;
            const inserted = await runQuery(prodConn, insertQuery);
            proxyAssetProd = await runQuery(prodConn, `SELECT *
                                                       FROM asset_proxy
                                                       WHERE id = ${inserted.insertId}`);
        } else {
            proxyAssetProd = ifExists;
        }
        if (proxyAssetProd[0].full_origin_url.includes('.css')) {
            const cssData = await getDataFromS3File("fable-tour-app-gamma", `${SOURCE_S3_PROXY_ASSET_PATH}/${proxyAssetProd[0].proxy_uri}`);
            const cssProxyUris = gatherProxyAssets(cssData);
            const cssProxyMap = await insertProxyAssetToProd(cssProxyUris, stagingConn, prodConn);
            for (let [key, value] of cssProxyMap) {
                proxyMap.set(key, value);
            }
        }
        await copyAssetsToProd(`${SOURCE_S3_PROXY_ASSET_PATH}/${proxyUri}`, `${DEST_S3_PROXY_ASSET_PATH}/${proxyAssetProd[0].proxy_uri}`);
        proxyMap.set(proxyUri, proxyAssetProd);
    }

    return proxyMap;
}

async function copyAssetsToProd(proxyUriStaging, proxyUriProd) {
    try {
        const copyParams = {
            CopySource: `${STAGING_BUCKET}/${proxyUriStaging}`,
            Bucket: PROD_BUCKET,
            Key: proxyUriProd
        };
        const copyCommand = new CopyObjectCommand(copyParams);
        await prodS3.send(copyCommand);
        console.log(`Successfully copied ${PROD_BUCKET}/${proxyUriProd}`);
    } catch (err) {
        console.error(`Error copying ${PROD_BUCKET}/${proxyUriProd}:`, err);
    }
}

async function runQuery(conn, query) {
    return await new Promise((resolve, reject) => {
        conn.query(query,
            function (queryErr, results) {
                if (queryErr) reject(queryErr);
                resolve(results);
            });
    });
}
