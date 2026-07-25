import { createHash } from 'node:crypto';
import { copyFile, mkdir, mkdtemp, readFile, rm, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { dirname, join, resolve } from 'node:path';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const AOSP_COMMIT = '45034f0663f960d9ee5fb0a101a4732b71f6e2f4';
const AOSP_SHA256 = '624335cca0afa6d58033c407ab23ccf07600ebd4bf0a5459817969cd679b42ed';
const SOURCE_URL =
  `https://android.googlesource.com/platform/frameworks/base/+/${AOSP_COMMIT}` +
  '/core/java/android/widget/NumberPicker.java?format=TEXT';
const SOURCE_RELATIVE_PATH = join(
  'android',
  'src',
  'main',
  'java',
  'com',
  'henninghall',
  'date_picker',
  'generated',
  'NumberPicker.java',
);

const repositoryRoot = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const patchPath = join(repositoryRoot, 'scripts', 'NumberPicker.patch');
const checkedInPath = join(repositoryRoot, SOURCE_RELATIVE_PATH);
const mode = process.argv[2];

if (mode !== 'generate' && mode !== 'check') {
  throw new Error('Usage: node scripts/number-picker.mjs <generate|check>');
}

const temporaryRoot = await mkdtemp(join(tmpdir(), 'react-native-date-picker-aosp-'));

try {
  const response = await fetch(SOURCE_URL, {
    headers: {
      'User-Agent': 'react-native-date-picker-source-generator',
    },
  });
  if (!response.ok) {
    throw new Error(`AOSP download failed with HTTP ${response.status}.`);
  }

  const encodedSource = (await response.text()).trim();
  const source = Buffer.from(encodedSource, 'base64');
  const sourceHash = createHash('sha256').update(source).digest('hex');
  if (sourceHash !== AOSP_SHA256) {
    throw new Error(`AOSP checksum mismatch: expected ${AOSP_SHA256}, received ${sourceHash}.`);
  }

  const generatedPath = join(temporaryRoot, SOURCE_RELATIVE_PATH);
  await mkdir(dirname(generatedPath), { recursive: true });
  await writeFile(generatedPath, source);

  const applyResult = spawnSync('git', ['apply', '--whitespace=nowarn', patchPath], {
    cwd: temporaryRoot,
    encoding: 'utf8',
  });
  if (applyResult.status !== 0) {
    throw new Error(`NumberPicker patch failed:\n${applyResult.stderr || applyResult.stdout}`);
  }

  const patchedSource = (await readFile(generatedPath, 'utf8')).replace(/\r\n/g, '\n');
  await writeFile(generatedPath, patchedSource, 'utf8');

  if (mode === 'generate') {
    await copyFile(generatedPath, checkedInPath);
    process.stdout.write(`Generated ${SOURCE_RELATIVE_PATH} from AOSP ${AOSP_COMMIT}.\n`);
  } else {
    const [expected, actual] = await Promise.all([
      readFile(generatedPath),
      readFile(checkedInPath),
    ]);
    if (!expected.equals(actual)) {
      throw new Error(`${SOURCE_RELATIVE_PATH} is stale. Run npm run number-picker:generate.`);
    }
    process.stdout.write('NumberPicker source is reproducible.\n');
  }
} finally {
  await rm(temporaryRoot, { recursive: true, force: true });
}
