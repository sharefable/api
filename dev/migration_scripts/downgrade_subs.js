const mysql = require('mysql');
const chargebee = require('chargebee');

chargebee.configure({
    site: '<>',
    api_key: '<>',
});

const dbConfig = {
    host: '<>',
    user: '<>',
    password: '<>',
    database: '<>',
    port: '<>'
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

async function downgradeSubscription() {
    const conn = await connectToDatabase();
    try {
        const subs = await new Promise((resolve, reject) => {
            conn.query(`SELECT *
                        FROM subscriptions
                        WHERE status = 'ACTIVE'
                          AND DATE(trial_ends_on)
                            < UTC_DATE() - INTERVAL 1 DAY
                          AND payment_plan_id IN
                              ('startup-1-USD-Yearly', 'startup-1-USD-Monthly', 'startup-3-USD-Monthly',
                               'startup-3-USD-Yearly', 'business-3-USD-Monthly',
                               'business-3-USD-Yearly', 'business-2-USD-Monthly',
                               'business-3-USD-Yearly');`, (queryErr, results) => {
                if (queryErr) reject(queryErr);
                resolve(results);
            });
        });


        const totalSubs = subs.length;
        let current = 1;
        for (const sub of subs) {
            const result = await chargebee.subscription.update_for_items(`${sub.cb_subscription_id}`, {
                subscription_items: [
                    {
                        item_price_id: "solo-4-USD-Yearly",
                        quantity: 1
                    }]
            }).request()
            console.log(`${current++}/${totalSubs}, Result for subscription id:  ${sub.cb_subscription_id} Status: ${result.subscription.status}`);
        }
    } catch (e) {
        console.log("Error : ", e);
    } finally {
        conn.end();
    }
}

downgradeSubscription().then(() => console.log('Done')).catch((e) => console.log(e));