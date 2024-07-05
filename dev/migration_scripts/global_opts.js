const mysql = require('mysql');

const dbConfig = {
    host: '<>',
    user: '<>',
    password: '<>',
    database: 'fable_tour_app',
    port: ''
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
    const settingsKey = 'DEFAULT_GLOBAL_OPTS';
    const globalOpts = await new Promise((resolve, reject) => {
        conn.query(`select v
                    from settings
                    where k = '${settingsKey}'`, (queryErr, results) => {
            if (queryErr) reject(queryErr);
            resolve(results);
        });
    });
    const globalOptsValue = globalOpts[0].v;

    let data = await new Promise((resolve, reject) => {
        conn.query('select * from tour', (queryErr, results) => {
            if (queryErr) reject(queryErr);
            resolve(results);
        });
    });


    for (const tour of data) {
        console.log('Migrating ', tour.belongs_to_org);

        const configExists = await new Promise((resolve, reject) => {
            conn.query(`select *
                        from entity_config_kv
                        where entity_id = ${tour.belongs_to_org}
                          AND config_key = 'GLOBAL OPTS'`, (queryErr, results) => {
                if (queryErr) reject(queryErr);
                resolve(results);
            });
        });

        if (configExists[0]) {
            console.log(`Config already exists for org ${tour.belongs_to_org}`);
        } else {
            await new Promise((resolve, reject) => {
                conn.query(`INSERT INTO entity_config_kv (created_at, updated_at, entity_id, entity_type, config_type,
                                                          config_key,
                                                          config_val)
                            VALUES (CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), ${tour.belongs_to_org},
                                    'Org', 2, 'GLOBAL OPTS', '${globalOptsValue}')`, (queryErr, results) => {
                    if (queryErr) reject(queryErr);
                    resolve(results);
                });
            });
        }
    }
    console.log('~~~ Completed');
})();
