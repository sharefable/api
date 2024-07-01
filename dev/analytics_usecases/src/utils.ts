const ENDPOINT = process.env.ENDPOINT as string;

export async function req(logs: any[]) {
  const resp = await fetch(ENDPOINT, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      logs: logs
    })
  });
  const text = await resp.text();
  console.log('>>>', text);
}