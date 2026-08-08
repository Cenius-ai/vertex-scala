/* theme.js — Dark mode toggle with localStorage persistence */

(function() {
  'use strict';

  // Apply saved theme on load (before paint)
  var savedTheme = localStorage.getItem('vertex-theme');
  if (savedTheme === 'dark') {
    document.documentElement.setAttribute('data-theme', 'dark');
  }

  // Toggle button
  document.addEventListener('DOMContentLoaded', function() {
    var toggle = document.getElementById('themeToggle');
    if (!toggle) return;

    toggle.addEventListener('click', function() {
      var current = document.documentElement.getAttribute('data-theme');
      var next = current === 'dark' ? 'light' : 'dark';
      document.documentElement.setAttribute('data-theme', next);
      localStorage.setItem('vertex-theme', next);
    });
  });
})();
