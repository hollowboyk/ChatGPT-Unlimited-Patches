import { readFile } from "node:fs/promises";
import assert from "node:assert/strict";

const manifest = JSON.parse(await readFile(new URL("../modules/modules.json", import.meta.url), "utf8"));
assert.equal(manifest.schemaVersion, 1, "Unsupported module manifest schema");
assert.equal(manifest.target.packageName, "com.openai.chatgpt");
assert.equal(manifest.policy.bypassSubscriptions, false);
assert.equal(manifest.policy.bypassServerLimits, false);
assert.equal(manifest.policy.extractCredentialsOrSessionTokens, false);
assert.equal(manifest.policy.accessHiddenServerData, false);

const expected = [
  "unlimited-research", "unlimited-images", "unlimited-voice", "unlimited-code",
  "unlimited-files", "unlimited-memory", "unlimited-agent", "unlimited-gpts",
  "unlimited-model-switcher", "unlimited-prompt", "unlimited-translator",
  "unlimited-pdf", "unlimited-web", "unlimited-backup"
];
const actual = manifest.modules.map(module => module.id);
assert.equal(actual.length, 14, "V1 must declare exactly 14 modules");
assert.deepEqual([...actual].sort(), [...expected].sort(), "Module IDs do not match the approved V1 scope");
assert.equal(new Set(actual).size, actual.length, "Duplicate module IDs detected");

const allowedStatuses = new Set(["planned", "blocked-on-verified-client-hooks", "implemented", "tested"]);
for (const module of manifest.modules) {
  assert.ok(module.name && module.scope, `Missing name/scope for ${module.id}`);
  assert.ok(allowedStatuses.has(module.implementationStatus), `Invalid status for ${module.id}`);
}
console.log(`Manifest validation passed: ${actual.length} modules, policy boundaries intact.`);
