import { createHash } from 'node:crypto';
import { existsSync, mkdtempSync, readdirSync, readFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, relative, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { spawnSync } from 'node:child_process';

const repositoryRoot = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const generator = resolve(
  repositoryRoot,
  'node_modules/react-native/scripts/generate-codegen-artifacts.js',
);
const mode = process.argv[2];

if (mode !== 'generate' && mode !== 'check') {
  throw new Error('Usage: node scripts/codegen.mjs <generate|check>');
}
if (!existsSync(generator)) {
  throw new Error('Install root dependencies before running Codegen.');
}

const runCodegen = (outputPath) => {
  const result = spawnSync(
    process.execPath,
    [
      generator,
      '--path',
      repositoryRoot,
      '--targetPlatform',
      'all',
      '--outputPath',
      outputPath,
      '--source',
      'library',
    ],
    {
      cwd: repositoryRoot,
      encoding: 'utf8',
    },
  );

  if (result.status !== 0) {
    process.stderr.write(result.stderr);
    process.stdout.write(result.stdout);
    throw new Error(`React Native Codegen exited with status ${result.status}.`);
  }
};

const collectHashes = (root) => {
  const hashes = new Map();
  const visit = (directory) => {
    const entries = readdirSync(directory, {
      withFileTypes: true,
    }).sort((left, right) => left.name.localeCompare(right.name));

    for (const entry of entries) {
      const absolutePath = join(directory, entry.name);
      if (entry.isDirectory()) {
        visit(absolutePath);
      } else if (entry.isFile()) {
        hashes.set(
          relative(root, absolutePath).replaceAll('\\', '/'),
          createHash('sha256').update(readFileSync(absolutePath)).digest('hex'),
        );
      }
    }
  };

  visit(root);
  return hashes;
};

const compareHashes = (left, right) => {
  if (left.size !== right.size) {
    return false;
  }
  for (const [path, hash] of left) {
    if (right.get(path) !== hash) {
      return false;
    }
  }
  return true;
};

if (mode === 'generate') {
  const output = resolve(repositoryRoot, 'build/codegen');
  rmSync(output, { force: true, recursive: true });
  runCodegen(output);
  console.log(`Generated React Native artifacts in ${relative(repositoryRoot, output)}.`);
} else {
  const first = mkdtempSync(join(tmpdir(), 'rn-date-picker-codegen-a-'));
  const second = mkdtempSync(join(tmpdir(), 'rn-date-picker-codegen-b-'));

  try {
    runCodegen(first);
    runCodegen(second);
    const firstGenerated = resolve(first, 'build/generated');
    const secondGenerated = resolve(second, 'build/generated');
    if (
      !existsSync(firstGenerated) ||
      !existsSync(secondGenerated) ||
      !compareHashes(collectHashes(firstGenerated), collectHashes(secondGenerated))
    ) {
      throw new Error('React Native Codegen output is not reproducible.');
    }
    console.log('React Native Codegen output is reproducible.');
  } finally {
    rmSync(first, { force: true, recursive: true });
    rmSync(second, { force: true, recursive: true });
  }
}
