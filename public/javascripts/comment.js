/* comment.js — AJAX commenting on questions and answers */

(function() {
  'use strict';

  document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('.comment-submit').forEach(function(btn) {
      btn.addEventListener('click', function(e) {
        e.preventDefault();
        var form = btn.closest('.comment-form');
        if (!form) return;

        var input = form.querySelector('.comment-input');
        if (!input) return;

        var body       = input.value.trim();
        var entityType = input.getAttribute('data-entity-type');
        var entityId   = parseInt(input.getAttribute('data-entity-id'), 10);

        if (!body) return;

        btn.disabled = true;

        fetch('/comments', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
          body: JSON.stringify({
            body: body,
            entityType: entityType,
            entityId: entityId
          })
        })
        .then(function(r) { return r.json(); })
        .then(function(data) {
          if (data.error) {
            alert(data.error);
            btn.disabled = false;
            return;
          }

          // Append new comment to list
          var list = document.getElementById('comments-' + entityType + '-' + entityId);
          if (!list) {
            btn.disabled = false;
            return;
          }

          var item = document.createElement('div');
          item.className = 'comment-item';
          item.innerHTML =
            '<span class="comment-author">' + escapeHtml(data.username) + '</span> ' +
            '<span class="comment-body">' + escapeHtml(data.body) + '</span> ' +
            '<span class="comment-date">' + escapeHtml(data.createdAt.split('T')[0]) + '</span>';

          list.appendChild(item);
          input.value = '';
          btn.disabled = false;
        })
        .catch(function(err) {
          console.error('Comment failed:', err);
          btn.disabled = false;
        });
      });
    });

    // Allow Enter to submit comments
    document.querySelectorAll('.comment-input').forEach(function(input) {
      input.addEventListener('keydown', function(e) {
        if (e.key === 'Enter') {
          e.preventDefault();
          var form = input.closest('.comment-form');
          if (form) {
            var submit = form.querySelector('.comment-submit');
            if (submit) submit.click();
          }
        }
      });
    });
  });

  function escapeHtml(str) {
    var div = document.createElement('div');
    div.appendChild(document.createTextNode(str));
    return div.innerHTML;
  }
})();
