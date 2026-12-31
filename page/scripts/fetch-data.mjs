// বিল্ডের আগে চলে: স্ক্রিনশট ও সর্বশেষ রিলিজের তথ্য নামায়। ব্যর্থ হলেও বিল্ড থামে না।
import { mkdir, writeFile, access } from 'node:fs/promises';

const base = 'https://omor.is-a.dev/CraftByte/assets/uploads/';
const shots = ['1798639635821', '1798639638051', '1798639640108'];
await mkdir('public/shots', { recursive: true });

// শেষের আইটেমটি অ্যাপের ব্যানার
const files = [...shots.map((id, i) => [id, `shot${i + 1}`]), ['1798639642787', 'banner']];

for (const [id, name] of files) {
  const out = `public/shots/${name}.webp`;
  try { await access(out); continue; } catch {}
  try {
    const r = await fetch(`${base}quran-bangla-${id}.webp`, { signal: AbortSignal.timeout(20000) });
    if (!r.ok || !r.headers.get('content-type')?.startsWith('image/')) throw new Error(`HTTP ${r.status}`);
    await writeFile(out, Buffer.from(await r.arrayBuffer()));
  } catch (e) {
    console.log(`::warning::ছবি ${name} নামানো যায়নি: ${e.message}`);
  }
}

const release = { version: '', date: '' };
try {
  const headers = process.env.GITHUB_TOKEN ? { authorization: `Bearer ${process.env.GITHUB_TOKEN}` } : {};
  const r = await fetch('https://api.github.com/repos/gh-builder-android/Quran/releases/latest', { headers, signal: AbortSignal.timeout(20000) });
  if (!r.ok) throw new Error(`HTTP ${r.status}`);
  const j = await r.json();
  release.version = String(j.tag_name ?? '').replace(/^v/, '');
  release.date = String(j.published_at ?? '').slice(0, 10);
} catch (e) {
  console.log(`::warning::রিলিজের তথ্য পাওয়া যায়নি: ${e.message}`);
}
await writeFile('src/release.json', JSON.stringify(release));
