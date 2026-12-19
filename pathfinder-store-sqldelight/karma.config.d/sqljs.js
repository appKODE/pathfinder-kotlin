// Serves the sql.js binary to the worker of the web tests, see the SQLDelight sql.js worker docs
const path = require("path");
const os = require("os");
const wasm = path.join(path.resolve("../../node_modules/sql.js/dist/"), "sql-wasm.wasm");

config.files.push({ pattern: wasm, served: true, watched: false, included: false, nocache: false });
config.proxies["/sql-wasm.wasm"] = path.join("/absolute/", wasm);

// the worker script is a separate webpack chunk: serve the whole output
const output = { path: path.join(os.tmpdir(), "_karma_webpack_") + Math.floor(Math.random() * 1000000) };
config.set({ webpack: { ...config.webpack, output } });
config.files.push({ pattern: `${output.path}/**/*`, watched: false, included: false });
