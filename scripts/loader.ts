import AWS from 'aws-sdk';
import mysql from 'mysql';
import fs from 'fs';
import {addMetaDataToExistingLoader, checkForCorrectMetaData} from "./loader-metadata";

const dbConfig = {
    host: process.env.DB_HOST,
    user: process.env.DB_USERNAME,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_DATABASE,
};

const bucketName: string = process.env.AWS_S3_BUCKET_NAME as string;
// If not running for STAGING OR PRODUCTION, use const rootQualifier = os.userInfo().username
const rootQualifier = process.env.ROOT_QUALIFIER;
const pathToLoaderFile = 'loader.json';
const indexFile = "index.json";

export const s3 = new AWS.S3({region: process.env.AWS_S3_REGION});

interface Tour {
    rid: string;
    asset_prefix_hash: string;
    display_name: string;
}

async function connectToDatabase(): Promise<mysql.Connection> {
    const connection = mysql.createConnection(dbConfig);

    return new Promise((resolve, reject) => {
        connection.connect((err: any) => {
            if (err) {
                console.error('Error connecting to MySQL database:', err);
                reject(err);
                return;
            }
            console.log('Connected to MySQL database!');
            resolve(connection);
        });
    });
}

async function getAllTours(): Promise<Tour[]> {
    const connection = await connectToDatabase();
    return new Promise((resolve, reject) => {
        const sqlQuery = 'SELECT * FROM tour';
        connection.query(sqlQuery, (queryErr: string, results: Tour[]) => {
            if (queryErr) {
                console.log('Error executing query:', queryErr);
                reject(queryErr);
                return;
            }
            resolve(results);
            connection.end();
        });
    });
}

const batch_size = 50;

async function createLoaderFileIfNotExist() {
    try {
        const allTours: Tour[] = await getAllTours();
        console.log(allTours.length + ' needs to be migrated');
        const batches: Tour[][] = [];
        while (allTours.length) {
            batches.push(allTours.splice(0, batch_size));
        }
        console.log('batches ', batches.length)
        for (const batch of batches) {
            await Promise.all(
                batch.map(async key => {
                    const path = generatePath(key.asset_prefix_hash);
                    if (await isFileExist(path)) {
                        if (!await checkForCorrectMetaData(path)) {
                            await addMetaDataToExistingLoader(path);
                            console.log(`tour=[${key.rid}] prefix=${key.asset_prefix_hash} loader exists. Updating metadata...`);
                        } else {
                            console.log(`tour=[${key.rid}] prefix=${key.asset_prefix_hash} loader exists. Skipping...`);
                        }
                    } else {
                        if (await isFileExist(generatePath(key.asset_prefix_hash, indexFile))) {
                            await uploadFileToS3(path)
                            console.log(`tour=[${key.rid}] prefix=${key.asset_prefix_hash} loader uploaded`);
                        } else {
                            console.log(`tour=[${key.rid}] prefix=${key.asset_prefix_hash} no file in s3. skipping... FATAL`);
                        }
                    }
                })
            )
        }
    } catch (error) {
        console.log('Error:', error);
    }
}

async function uploadFileToS3(path: string) {
    const params = {
        Bucket: bucketName,
        Key: path,
        Body: fs.readFileSync('loader.json', 'utf-8'),
        ContentType: 'application/json',
        CacheControl: 'max-age=0'
    };
    await s3.upload(params).promise();
}

async function isFileExist(path: string): Promise<boolean> {
    const params = {
        Bucket: bucketName,
        Key: path,
    };

    try {
        await s3.headObject(params).promise();
        return true;
    } catch (err: any) {
        if (err.code === 'NotFound') {
            return false;
        } else {
            throw err;
        }
    }
}

function generatePath(path: string, filename = pathToLoaderFile): string {
    return `${rootQualifier}/tour/${path}/${filename}`;
}

(async function () {
    await createLoaderFileIfNotExist();
    console.log('--- Done ---');
})();
