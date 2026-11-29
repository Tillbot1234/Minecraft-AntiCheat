import 'dotenv/config';
import mineflayer from 'mineflayer';

const host = process.env.MINECRAFT_HOST;
const port = Number(process.env.MINECRAFT_PORT || 25565);
const version = process.env.MINECRAFT_VERSION || false;
const profiles = [
  { id: 'ai-01', label: 'RechnerBot-01', env: 'BOT_01_EMAIL', style: 'freundlich und hilfsbereit' },
  { id: 'ai-02', label: 'RechnerBot-02', env: 'BOT_02_EMAIL', style: 'ruhig und sachlich' },
  { id: 'ai-03', label: 'RechnerBot-03', env: 'BOT_03_EMAIL', style: 'neugierig und aufmerksam' },
  { id: 'ai-04', label: 'RechnerBot-04', env: 'BOT_04_EMAIL', style: 'humorvoll und respektvoll' },
  { id: 'ai-05', label: 'RechnerBot-05', env: 'BOT_05_EMAIL', style: 'technikbegeistert und hilfsbereit' }
];

if (!host) throw new Error('MINECRAFT_HOST fehlt. Bitte bots/.env konfigurieren.');
const configured = profiles.map(profile => ({ ...profile, email: process.env[profile.env] }));
const missing = configured.filter(profile => !profile.email);
if (missing.length) {
  throw new Error('Es fehlen Konten: ' + missing.map(profile => profile.env).join(', ')
    + '. Für jeden Bot wird ein eigenes Minecraft-Konto benötigt.');
}
if (new Set(configured.map(profile => profile.email.toLowerCase())).size !== 5) {
  throw new Error('Jeder der fünf Bots muss ein eigenes Konto verwenden.');
}

const active = new Map();
const recent = new Map();
const cooldowns = new Map();
const botUsernames = new Set();

function makeReply(profile, message, player) {
  const text = message.toLowerCase();
  let answer;
  if (/\b(hallo|hi|hey|moin)\b/.test(text)) answer = 'Hallo ' + player + '! Schön, dich zu sehen.';
  else if (/\b(redstone|farm|schaltung)\b/.test(text)) answer = 'Bei Redstone helfen klare Teilschritte: erst Eingang, dann Logik, dann Ausgang testen.';
  else if (/\b( bauen|bau|haus|basis)\b/.test(text)) answer = 'Plane zuerst den Grundriss und sichere die Materialien. Was möchtest du bauen?';
  else if (/\b(wo|wie|hilfe|help|frage)\b/.test(text)) answer = 'Ich helfe gern. Beschreib kurz, was du erreichen möchtest.';
  else if (/\b(danke|thx)\b/.test(text)) answer = 'Gern geschehen!';
  else answer = 'Interessant! Erzähl mir etwas mehr dazu, dann überlegen wir gemeinsam.';
  if (profile.id === 'ai-02') answer = answer.replace('!', '.');
  if (profile.id === 'ai-03') answer += ' Was hast du schon ausprobiert?';
  if (profile.id === 'ai-04') answer += ' Minecraft-Pläne sind schließlich die besten Pläne.';
  if (profile.id === 'ai-05') answer += ' Wir können das Schritt für Schritt durchdenken.';
  return answer;
}

function connect(profile) {
  let bot;
  let reconnectDelay = 5000;
  let reconnectTimer;
  let intentionallyStopped = false;

  const start = () => {
    console.log('Verbinde ' + profile.label + ' mit ' + host + ':' + port);
    bot = mineflayer.createBot({
      host, port, username: profile.email, auth: 'microsoft',
      ...(version ? { version } : {})
    });
    active.set(profile.id, bot);

    bot.once('login', () => {
      reconnectDelay = 5000;
      console.log(profile.label + ' ist als ' + bot.username + ' verbunden.');
      botUsernames.add(bot.username.toLowerCase());
    });

    bot.on('chat', (username, message) => {
      if (!username || username.toLowerCase() === bot.username.toLowerCase()
          || botUsernames.has(username.toLowerCase())) return;
      if (message.length > 300) return;
      const mention = new RegExp('(?:^|\\s|@)' + profile.label + '(?:\\s*[:,]?\\s*)(.*)', 'i');
      const match = message.match(mention);
      if (!match) return;
      const key = profile.id + ':' + username.toLowerCase();
      const now = Date.now();
      if (now - (cooldowns.get(key) || 0) < 4000) return;
      cooldowns.set(key, now);
      const prompt = (match[1] || '').trim();
      if (!prompt) return;
      const history = recent.get(key) || [];
      history.push({ player: username, text: prompt, at: now });
      if (history.length > 8) history.shift();
      recent.set(key, history);
      const answer = makeReply(profile, prompt, username);
      bot.chat('[' + profile.label + '] ' + answer);
      history.push({ bot: profile.label, text: answer, at: Date.now() });
      if (history.length > 8) history.shift();
    });

    bot.on('kicked', reason => console.warn(profile.label + ' wurde getrennt:', reason));
    bot.on('error', error => console.error(profile.label + ':', error.message));
    bot.once('end', () => {
      active.delete(profile.id);
      if (intentionallyStopped) return;
      console.warn(profile.label + ' getrennt. Neuer Versuch in ' + reconnectDelay / 1000 + 's.');
      reconnectTimer = setTimeout(start, reconnectDelay);
      reconnectDelay = Math.min(reconnectDelay * 2, 120000);
    });
  };

  start();
  return () => {
    intentionallyStopped = true;
    clearTimeout(reconnectTimer);
    const current = active.get(profile.id);
    if (current) current.quit('Bot-Prozess wird beendet.');
  };
}

const stops = [];
for (let index = 0; index < configured.length; index++) {
  stops.push(connect(configured[index]));
  await new Promise(resolve => setTimeout(resolve, 12000));
}
console.log('Alle fünf Bot-Clients wurden gestartet. Ctrl+C beendet sie.');
process.on('SIGINT', () => { stops.forEach(stop => stop()); process.exit(0); });
process.on('SIGTERM', () => { stops.forEach(stop => stop()); process.exit(0); });
