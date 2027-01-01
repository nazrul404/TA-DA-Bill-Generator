// VERSION ও FILES ডিপ্লয়ের সময় GitHub Actions বসিয়ে দেয়।
const VERSION = '__VERSION__';
const FILES = [/*PRECACHE*/];
const CACHE = 'tada-' + VERSION;

self.addEventListener('install', event => {
  event.waitUntil(caches.open(CACHE).then(c => c.addAll(['./', ...FILES])));
});

self.addEventListener('activate', event => {
  event.waitUntil(caches.keys().then(keys =>
    Promise.all(keys.filter(k => k.startsWith('tada-') && k !== CACHE).map(k => caches.delete(k)))));
});

self.addEventListener('fetch', event => {
  const request = event.request;
  if (request.method !== 'GET' || new URL(request.url).origin !== self.location.origin) return;
  event.respondWith(caches.match(request, { ignoreSearch: true }).then(hit =>
    hit || fetch(request).catch(() => request.mode === 'navigate' ? caches.match('./') : Response.error())));
});
