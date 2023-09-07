import {s3} from "./loader";

export async function addMetaDataToExistingLoader(path: string) {
    const copyParams = {
        Bucket: process.env.AWS_S3_BUCKET_NAME as string,
        CopySource: `/${process.env.AWS_S3_BUCKET_NAME}/${path}`,
        Key: path,
        MetadataDirective: 'REPLACE',
        ContentType: 'application/json',
        CacheControl: 'max-age=0',
    };
    await s3.copyObject(copyParams).promise();
}

export async function checkForCorrectMetaData(path: string): Promise<boolean> {
    const params = {
        Bucket: process.env.AWS_S3_BUCKET_NAME as string,
        Key: path,
    };

    const existingMetadata = await s3.headObject(params).promise();
    return existingMetadata.ContentType === 'application/json' && existingMetadata.CacheControl === 'max-age=0';

}