const mysql = require('mysql');

const dbConfig = {
    host: 'localhost',
    user: 'root',
    password: 'root',
    database: 'fable_tour_app',
    port: 3308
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

(async function run() {
    const conn = await connectToDatabase();

    let data = await new Promise((resolve, reject) => {
        conn.query('select * from tour', (queryErr, results) => {
            if (queryErr) reject(queryErr);
            resolve(results);
        });
    });

    console.log(`Total tours found: ${data.length}`);
    const batchSize = 100;
    for (let i = 0; i < data.length; i += batchSize) {
        const batchTour = data.slice(i, i + batchSize);

        await Promise.all([
            batchTour.map(async (tour) => {
                let tourWithScreens = [];
                let resp;
                try {
                    resp = await fetch(`http://localhost:8080/v1/tour?rid=${tour.rid}&s=1`, {
                        method: 'GET',
                        headers: {
                            'Content-Type': 'application/json'
                        },
                    });

                    if (resp.status === 200) {
                        const data = (await resp.json()).data;
                        if (!data.screens || data.screens.length === 0) {
                            console.log(`Screens not present for rid [${tour.id}]`);
                            return;
                        }
                        tourWithScreens = data.screens;
                        tourWithScreens.sort((a, b) => a.id - b.id);
                        if (!tourWithScreens[0].hasOwnProperty('thumbnail')) {
                            console.log(`Thumbnail property for screen rid: ${tourWithScreens[0].rid}`)
                            return;
                        }
                        if (tourWithScreens[0].thumbnail === '') {
                            console.log(`Thumbnail is not present for screen rid: ${tourWithScreens[0].rid}`)
                            return;
                        }
                        await conn.query(`UPDATE tour
                                          SET info='${JSON.stringify({thumbnail: tourWithScreens[0].thumbnail})}'
                                          where tour.rid = '${tour.rid}'`);
                        console.log(`--------- Completed: Thumbnail assigned for ${tour.id} ------`);
                    } else {
                        console.log(`----- API response of screens ${resp.status} -----`);
                    }
                } catch (e) {
                    console.log(e.stack);
                }
            })
        ]);
    }
})();

