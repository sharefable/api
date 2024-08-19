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

async function setFrameSettings() {
    const conn = await connectToDatabase();
    try {
        const tours = await new Promise((resolve, reject) => {
            conn.query(`select *
                        from tour
                        where entity_type = 0`, (queryErr, results) => {
                if (queryErr) reject(queryErr);
                resolve(results);
            });
        });

        const tourLength = tours.length;
        let currentTour = 1;
        for (const tour of tours) {
            console.log(`Update:  ${currentTour++}/${tourLength}`);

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
    } finally {
        conn.end();
    }
}

setFrameSettings().catch(err => console.error('Error processing data:', err));










