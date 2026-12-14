// Lets the CSS know JavaScript is on (needed for the mobile menu)
document.documentElement.classList.add('js');

// 1. Mobile menu
const menuBtn = document.querySelector('.menu-btn');
const menu = document.getElementById('menu');

function setMenu(open) {
  menu.classList.toggle('open', open);
  menuBtn.setAttribute('aria-expanded', open);
  menuBtn.textContent = open ? 'Close' : 'Menu';
}
menuBtn.addEventListener('click', () => setMenu(!menu.classList.contains('open')));
menu.addEventListener('click', (e) => { if (e.target.tagName === 'A') setMenu(false); });

// 2. Highlight the nav link for the section on screen
const sections = [...document.querySelectorAll('main section')];
const links = [...menu.querySelectorAll('a')];

function markCurrent() {
  const atBottom = window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 4;
  let current = sections[0];
  sections.forEach((s) => { if (s.getBoundingClientRect().top < window.innerHeight * 0.4) current = s; });
  if (atBottom) current = sections[sections.length - 1];
  links.forEach((a) => a.classList.toggle('current', a.getAttribute('href') === '#' + current.id));
}
window.addEventListener('scroll', markCurrent, { passive: true });
markCurrent();

// 3. Slide items in as you scroll to them
const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

if ('IntersectionObserver' in window && !reduceMotion) {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        entry.target.classList.remove('below');
        observer.unobserve(entry.target);
      }
    });
  }, { threshold: 0.15 });

  document.querySelectorAll('[data-reveal]').forEach((el) => {
    // Only hide what starts below the screen
    if (el.getBoundingClientRect().top > window.innerHeight) {
      el.classList.add('below');
      observer.observe(el);
    }
  });
}

// 4. Copy email button
const copyBtn = document.getElementById('copy');
const email = document.getElementById('email');

function selectEmail() {
  const range = document.createRange();
  range.selectNodeContents(email);
  const selection = window.getSelection();
  selection.removeAllRanges();
  selection.addRange(range);
  copyBtn.textContent = 'Selected, now copy';
}

copyBtn.addEventListener('click', () => {
  if (!navigator.clipboard) return selectEmail();
  navigator.clipboard.writeText(email.textContent.trim()).then(() => {
    copyBtn.textContent = 'Copied';
    setTimeout(() => { copyBtn.textContent = 'Copy email'; }, 2000);
  }, selectEmail);
});