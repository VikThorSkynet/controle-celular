// Claude de mentira -> ponte de verdade (local) -> código do app -> volta
import { spawn } from "node:child_process";
import assert from "node:assert/strict";
const [, , classes, json] = process.argv;
const BASE = "http://127.0.0.1:8799", CHAVE = "a".repeat(64);
const espera = (ms) => new Promise((r) => setTimeout(r, ms));
const ok = (n) => console.log("ok ", n);
const post = (corpo, chave = CHAVE) =>
  fetch(BASE + "/mcp", { method: "POST", headers: { authorization: "Bearer " + chave, "content-type": "application/json" }, body: JSON.stringify(corpo) });
let id = 0;
const rpc = async (method, params) => (await post({ jsonrpc: "2.0", id: ++id, method, params })).json();
const usar = async (name, args = {}) => (await rpc("tools/call", { name, arguments: args })).result;
const celular = (chave = CHAVE) => {
  const p = spawn("java", ["-cp", `${classes}:${json}`, "br.com.agentecelular.CelularFalso", BASE, chave]);
  p.saida = "";
  p.stdout.on("data", (d) => (p.saida += d));
  p.fim = new Promise((r) => p.on("close", r));
  return p;
};
const w = spawn("npx", ["wrangler", "dev", "--port", "8799", "--inspector-port", "9301", "--ip", "127.0.0.1", "--var", "CHAVE:" + CHAVE], { cwd: "ponte", detached: true, stdio: "ignore", env: { ...process.env, CI: "1", WRANGLER_SEND_METRICS: "false" } });
const semChave = spawn("npx", ["wrangler", "dev", "--port", "8798", "--inspector-port", "9302", "--ip", "127.0.0.1", "--var", "CHAVE:cole-aqui-a-chave-mostrada-no-app"], { cwd: "ponte", detached: true, stdio: "ignore", env: { ...process.env, CI: "1", WRANGLER_SEND_METRICS: "false" } });
let c;
try {
  for (let i = 0; i < 60; i++) { try { await fetch(BASE); break; } catch { await espera(500); } }
  assert.equal((await post({ jsonrpc: "2.0", id: 1, method: "tools/list" }, "errada")).status, 401); ok("chave errada é recusada");
  assert.equal((await fetch(BASE + "/celular/buscar")).status, 401); ok("busca sem chave é recusada");
  for (let i = 0; i < 60; i++) { try { await fetch("http://127.0.0.1:8798"); break; } catch { await espera(500); } }
  assert.equal((await fetch("http://127.0.0.1:8798/mcp", { method: "POST", headers: { authorization: "Bearer cole-aqui-a-chave-mostrada-no-app" }, body: "{}" })).status, 500); ok("ponte sem chave de verdade não funciona");
  const i = await rpc("initialize", { protocolVersion: "2025-06-18", capabilities: {}, clientInfo: { name: "t", version: "1" } });
  assert.equal(i.result.protocolVersion, "2025-06-18"); ok("Claude conecta com o celular desligado");
  assert.equal((await post({ jsonrpc: "2.0", method: "notifications/initialized" })).status, 202); ok("notificação aceita");
  assert.equal((await rpc("tools/list")).result.tools.length, 6); ok("6 ferramentas listadas");
  assert.match((await usar("ver_tela")).content[0].text, /desligado/); ok("celular desligado avisa na hora");
  assert.ok((await rpc("tools/call", { name: "formatar" })).error); ok("ferramenta desconhecida é recusada");

  c = celular(); await espera(2500);
  let r = await usar("ver_tela"); assert.equal(r.content[0].text, "App: teste ção"); ok("ver_tela volta com acentos");
  r = await usar("ver_tela", { print: true }); assert.equal(r.content[1].data.length, 400000); ok("print grande chega inteiro");
  r = await usar("tocar", { x: 10, y: 20 }); assert.match(r.content[0].text, /^tocar/); ok("tocar chega ao celular");
  r = await usar("digitar", { texto: "x" }); assert.ok(r.isError); assert.match(r.content[0].text, /só do usuário/); ok("recusa do celular chega ao Claude");
  const t0 = Date.now(); for (let n = 0; n < 20; n++) await usar("tocar", { x: n, y: n }); ok(`20 toques seguidos: ${Math.round((Date.now() - t0) / 20)} ms cada, na ponte local`);
  const v = await Promise.all([1, 2, 3].map((n) => usar("tocar", { x: n, y: 0 }))); assert.deepEqual(v.map((x) => x.content[0].text.match(/"x":(\d)/)[1]), ["1", "2", "3"]); ok("pedidos juntos não se misturam");
  r = await usar("tecla", { nome: "recentes" }); assert.match(r.content[0].text, /PARAR/); ok("PARAR chega ao Claude");
  await c.fim; assert.match(c.saida, /TERMINOU/); assert.match((await usar("ver_tela")).content[0].text, /desligado/); ok("depois do PARAR nada mais é aceito");

  c = celular("b".repeat(64)); await c.fim; assert.match(c.saida, /recusou a chave/); ok("app com chave errada para sozinho");

  // celular que pega o comando e some: o Claude recebe aviso e o comando não se repete
  c = null; const ac = new AbortController();
  const busca = fetch(BASE + "/celular/buscar", { headers: { authorization: "Bearer " + CHAVE }, signal: ac.signal });
  await espera(300); const pedido = usar("tocar", { x: 1, y: 1 }); await (await busca).json();
  assert.match((await pedido).content[0].text, /Leia a tela antes de repetir/); ok("resposta perdida gera aviso após 45 s");
  console.log("ponta a ponta passou");
} finally {
  c?.kill(); for (const p of [w, semChave]) try { process.kill(-p.pid); } catch {}
}
