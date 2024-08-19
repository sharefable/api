const mysql = require('mysql');

const dbConfig = {
    host: 'localhost',
    user: 'root',
    password: 'root',
    database: 'fable_tour_app',
};

async function connectToDatabase() {
    const connection = mysql.createConnection(dbConfig);

    return new Promise((resolve, reject) => {
        connection.connect((err) => {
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

async function processBatch(offset, limit, conn, len) {
    const tours = await new Promise((resolve, reject) => {
        conn.query(`select *
                    from tour LIMIT ${limit}
                    OFFSET ${offset}`, (queryErr, results) => {
            if (queryErr) reject(queryErr);
            resolve(results);
        });
    });

    let pointer = offset + 1;
    for (const tour of tours) {
        console.log(`Update:  ${pointer++}/${len}`);

        let infoColumn = JSON.parse(tour.info);

        if (infoColumn === null) {
            infoColumn = {frameSettings: "NOFRAME"};
        }

        if (!(infoColumn.hasOwnProperty('frameSettings'))) {
            infoColumn = {...infoColumn, frameSettings: "NOFRAME"};
        }

        const updateQuery = `UPDATE tour
                             SET info = '${JSON.stringify(infoColumn)}'
                             WHERE id = ${tour.id};`;

        await new Promise((resolve, reject) => {
            conn.query(updateQuery, (queryErr, results) => {
                if (queryErr) reject(queryErr);
                resolve(results);
            });
        });


    }

    console.log(` --------------- Processed batch with offset ${offset} -------------`);
}

async function processAllData() {
    const limit = 100;
    let offset = 0;
    const conn = await connectToDatabase();
    try {
        const countResult = await new Promise((resolve, reject) => {
            conn.query(`SELECT COUNT(*) AS count
                        FROM tour`, (queryErr, results) => {
                if (queryErr) reject(queryErr);
                resolve(results);
            });
        });

        const totalCount = countResult[0].count;
        console.log(`----------------------- Total tour present ${totalCount} ----------------`);

        while (offset < totalCount) {
            await processBatch(offset, limit, conn, totalCount);
            offset += limit;
        }
        console.log('All rows have been processed.');
    } finally {
        conn.end();
    }
}

processAllData().catch(err => console.error('Error processing data:', err));










