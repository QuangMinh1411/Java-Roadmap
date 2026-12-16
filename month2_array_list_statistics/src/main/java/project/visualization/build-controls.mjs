import { readFile, writeFile } from 'node:fs/promises';
const directory = new URL('./', import.meta.url);
const stage = await readFile(new URL('gradebook.stage.html', directory), 'utf8');
const controls = await readFile(new URL('controls.js', directory), 'utf8');
const html = stage.replace('</body>', '<script>\n' + controls + '\n</script>\n</body>');
await writeFile(new URL('gradebook-interactive.html', directory), html);
console.log('Đã tạo gradebook-interactive.html với điều khiển từng bước.');
