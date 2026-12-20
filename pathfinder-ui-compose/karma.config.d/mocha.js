// Compose UI tests take more than mocha's default 2 s per test on a loaded CI runner (allTests runs every target at once)
config.client = config.client || {};
config.client.mocha = Object.assign({}, config.client.mocha, { timeout: 30000 });
