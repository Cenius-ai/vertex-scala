/* vote.js — AJAX voting on questions and answers */

(function() {
  'use strict';

  document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('.vote-btn.vote-active').forEach(function(btn) {
      btn.addEventListener('click', function(e) {
        e.preventDefault();
        var col = btn.closest('.vote-col');
        if (!col) return;

        var votableType = col.getAttribute('data-votable-type');
        var votableId   = parseInt(col.getAttribute('data-votable-id'), 10);
        var value       = parseInt(btn.getAttribute('data-value'), 10);

        fetch('/votes', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
          body: JSON.stringify({
            votableType: votableType,
            votableId: votableId,
            value: value
          })
        })
        .then(function(r) { return r.json(); })
        .then(function(data) {
          // Update vote score display
          var scoreEl = document.getElementById('vote-score-' + votableType + '-' + votableId);
          if (!scoreEl) return;

          // Fetch updated total (simplified — in production, the server returns the new total)
          var currentScore = parseInt(scoreEl.textContent, 10) || 0;

          // Clear all vote states
          col.querySelectorAll('.vote-btn').forEach(function(b) {
            b.classList.remove('voted-up', 'voted-down');
          });

          if (data.action === 'removed') {
            scoreEl.textContent = currentScore - value;
          } else if (data.action === 'changed') {
            scoreEl.textContent = currentScore + (value * 2);
            if (value === 1) btn.classList.add('voted-up');
            else btn.classList.add('voted-down');
          } else if (data.action === 'created') {
            scoreEl.textContent = currentScore + value;
            if (value === 1) btn.classList.add('voted-up');
            else btn.classList.add('voted-down');
          }
        })
        .catch(function(err) {
          console.error('Vote failed:', err);
        });
      });
    });
  });
})();
