/* Pause the idle animations of tiles that are off-screen. Works with icon-effects.css (section 6). */
(function () {
  if (!('IntersectionObserver' in window)) return;
  var io = new IntersectionObserver(function (entries) {
    entries.forEach(function (e) {
      if (e.isIntersecting) e.target.removeAttribute('data-fx-paused');
      else e.target.setAttribute('data-fx-paused', '');
    });
  }, { rootMargin: '80px' });
  function watch(root) { (root || document).querySelectorAll('.fx-svc').forEach(function (el) { io.observe(el); }); }
  watch();
  new MutationObserver(function (m) { m.forEach(function (x) { x.addedNodes.forEach(function (n) { if (n.nodeType === 1) { if (n.matches && n.matches('.fx-svc')) io.observe(n); watch(n); } }); }); })
    .observe(document.body, { childList: true, subtree: true });
  document.addEventListener('visibilitychange', function () {
    document.querySelectorAll('.fx-svc').forEach(function (el) { if (document.hidden) el.setAttribute('data-fx-paused', ''); });
  });
})();
