import * as dotenv from 'dotenv';
import AWS from 'aws-sdk';
import mysql from 'mysql';
import fs from 'fs';

dotenv.config();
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

const s3 = new AWS.S3({region: process.env.AWS_S3_REGION});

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

async function createLoaderFileIfNotExist() {
    try {
        const allTours: Tour[] = await getAllTours();
        for (const key of allTours) {
            const path = generatePath(key.asset_prefix_hash);
            if (await isFileExist(path)) {
                console.log(`For tour ${key.display_name} with rid ${key.rid} a loader path already exists in S3`)
            } else {
                await uploadFileToS3(path)
                console.log(`For tour ${key.display_name} with rid ${key.rid} a loader path is created successfully in S3`);
            }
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

function generatePath(path: string): string {
    return `${rootQualifier}/tour/${path}/${pathToLoaderFile}`;
}

createLoaderFileIfNotExist();
