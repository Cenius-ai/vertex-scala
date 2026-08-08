/* main.js — scroll progress bar */

(function() {
  'use strict';

  var bar = document.getElementById('scrollProgress');
  if (!bar) return;

  window.addEventListener('scroll', function() {
    var docH = document.documentElement.scrollHeight - document.documentElement.clientHeight;
    if (docH <= 0) { bar.style.width = '0%'; return; }
    var scrolled = window.scrollY / docH * 100;
    bar.style.width = scrolled + '%';
  }, { passive: true });

  // Flash auto-dismiss
  var flash = document.querySelector('.flash');
  if (flash) {
    setTimeout(function() {
      flash.style.opacity = '0';
      flash.style.transition = 'opacity 0.5s ease';
      setTimeout(function() { if (flash.parentNode) flash.remove(); }, 500);
    }, 4000);
  }
})();
