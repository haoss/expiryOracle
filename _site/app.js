const select = selector => document.querySelector(selector);

// Add the Google Play listing URL here once the app is published.
const googlePlayUrl = '';
if (googlePlayUrl) {
  for (const link of document.querySelectorAll('[data-play-store]')) {
    link.href = googlePlayUrl;
    link.target = '_blank';
    link.rel = 'noopener noreferrer';
    link.removeAttribute('aria-disabled');
  }
}

const languageKey = 'expiryOracle.language';
const languageButtons = document.querySelectorAll('[data-lang]');
const picker = select('.language-picker select');
let language = 'en';

// Keep the original English strings for switching back, including accessible names.
const translated = [];
for (const [data, attribute] of Object.entries({
  i18n: null, label: 'aria-label', content: 'content', alt: 'alt'
})) {
  for (const element of document.querySelectorAll('[data-' + data + ']')) {
    const key = element.dataset[data];
    languages.en[key] ??= attribute ? element.getAttribute(attribute) : element.textContent;
    translated.push({ element, key, attribute });
  }
}

function setLanguage(code) {
  if (!Object.hasOwn(languages, code)) return;
  language = code;
  document.documentElement.lang = code;
  for (const { element, key, attribute } of translated) {
    const text = languages[code][key] ?? languages.en[key];
    if (attribute) element.setAttribute(attribute, text);
    else element.textContent = text;
  }
  for (const button of languageButtons) {
    button.setAttribute('aria-pressed', String(button.dataset.lang === code));
  }
  picker.value = code;
  select('.language-picker span').textContent = code.toUpperCase();
}

function chooseLanguage(code) {
  setLanguage(code);
  try { localStorage.setItem(languageKey, code); } catch { /* Storage may be disabled. */ }
}
for (const button of languageButtons) {
  button.addEventListener('click', () => chooseLanguage(button.dataset.lang));
}
picker.addEventListener('change', () => chooseLanguage(picker.value));
try { setLanguage(localStorage.getItem(languageKey) || 'en'); } catch { /* Keep English. */ }

const menu = select('.menu');
const nav = select('#nav');
function toggleMenu(open) {
  nav.classList.toggle('open', open);
  menu.setAttribute('aria-expanded', String(open));
}
menu.addEventListener('click', () => toggleMenu(!nav.classList.contains('open')));
document.addEventListener('click', event => {
  if (!menu.contains(event.target)) toggleMenu(false);
});
document.addEventListener('keydown', event => {
  if (event.key === 'Escape' && nav.classList.contains('open')) {
    toggleMenu(false);
    menu.focus();
  }
});
document.addEventListener('focusin', event => {
  if (!event.target.closest('.bar')) toggleMenu(false);
});

for (const dialog of document.querySelectorAll('dialog')) {
  dialog.querySelector('.close').addEventListener('click', () => dialog.close());
  dialog.addEventListener('click', event => {
    if (event.target !== dialog) return;
    const box = dialog.getBoundingClientRect();
    if (event.clientX < box.left || event.clientX > box.right ||
        event.clientY < box.top || event.clientY > box.bottom) dialog.close();
  });
}

const demo = select('#demo');
let timer;
function showStep(id, title) {
  select('#demo-heading').textContent = title;
  for (const name of ['choose','scanning','result']) select('#' + name).hidden = name !== id;
}
function reset() {
  clearTimeout(timer);
  showStep('choose', languages[language].demoTitle);
}
demo.addEventListener('close', reset);
for (const button of document.querySelectorAll('[data-demo]')) {
  button.addEventListener('click', () => {
    reset();
    demo.showModal();
    select('[data-scan]').focus();
  });
}
select('#again').addEventListener('click', () => {
  reset();
  select('[data-scan]').focus();
});
for (const button of document.querySelectorAll('[data-scan]')) {
  button.addEventListener('click', () => {
    const { stages } = demoText[language];
    const pack = demoText[language][button.dataset.scan];
    showStep('scanning', button.textContent);
    demo.querySelector('.close').focus();
    const start = performance.now();
    function update() {
      const elapsed = performance.now() - start;
      const step = Math.floor(elapsed / 1000);
      if (step < stages.length) {
        select('#scanning p').textContent = stages[step];
        select('progress').value = step + 1;
        timer = setTimeout(update, (step + 1) * 1000 - elapsed);
        return;
      }
      const [reading, verdict] = pack[0];
      pack.push(pack.shift());
      select('#reading').textContent = reading;
      select('#result blockquote').textContent = verdict;
      showStep('result', languages[language].verdict);
      select('#again').focus({preventScroll:true});
      demo.scrollTop = 0;
    }
    update();
  });
}

const gallery = select('#gallery');
const images = ['home', 'scanner', 'result'];
let current = 0;
function showImage(index) {
  current = (index + images.length) % images.length;
  const file = images[current];
  const caption = languages[language].captions[current];
  const img = gallery.querySelector('img');
  img.src = 'assets/' + file + '.webp';
  img.alt = 'Expiry Oracle. ' + caption;
  select('.controls span').textContent = caption + ' · ' + (current + 1) + '/3';
}
select('#screens').addEventListener('click', () => {
  showImage(0);
  gallery.showModal();
});
select('.controls button:first-child').addEventListener('click', () => showImage(current - 1));
select('.controls button:last-child').addEventListener('click', () => showImage(current + 1));
gallery.addEventListener('keydown', event => {
  if (event.key === 'ArrowRight') showImage(current + 1);
  if (event.key === 'ArrowLeft') showImage(current - 1);
});

const sparks = select('.sparks');
const points = [[-5,34],[2,13],[1,86],[32,9],[36,47],[46,61],[51,37],
                [56,80],[62,13],[66,86],[89,79],[94,30],[99,57],[102,22],[52,20]];
points.forEach(([x,y],i) => {
  const spark = document.createElement('i');
  spark.style.cssText = `left:${x}%;top:${y}%;animation-delay:-${i * 1.7}s`;
  sparks.append(spark);
});
if ('IntersectionObserver' in window) {
  new IntersectionObserver(([entry]) => {
    sparks.parentElement.classList.toggle('rest', !entry.isIntersecting);
  }).observe(sparks);
}
