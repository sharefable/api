(async function startCopyingTours() {
    try {
        const resp = await fetch('http://localhost:8080/v1/m/cpytrdifforg', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                email: 'john@hmail.com',
                orgId: 45,
                rids: [
                    'demo-1',
                    'demo-2'
                ]
            })
        });
        console.log('resp', resp.status)
        console.log('resp', (await resp.json()).data);
    } catch (e) {
        console.error('Error', e.stack);
    }
})();