/* Chuyen tieng Viet <-> English. Giu lua chon trong localStorage, nhung
   van chay dung neu localStorage bi chan (cua so an danh). */
(function () {
  var KEY = "cg-lang";
  function read() { try { return localStorage.getItem(KEY); } catch (e) { return null; } }
  function save(v) { try { localStorage.setItem(KEY, v); } catch (e) {} }

  function apply(lang) {
    document.documentElement.lang = lang;
    var i, els = document.querySelectorAll(".vi, .en");
    for (i = 0; i < els.length; i++) {
      els[i].hidden = !els[i].classList.contains(lang);
    }
    var btns = document.querySelectorAll(".langsw button");
    for (i = 0; i < btns.length; i++) {
      btns[i].setAttribute("aria-pressed", String(btns[i].dataset.lang === lang));
    }
    save(lang);
  }

  var start = read();
  if (start !== "vi" && start !== "en") {
    start = (navigator.language || "vi").toLowerCase().indexOf("vi") === 0 ? "vi" : "en";
  }
  apply(start);

  document.addEventListener("click", function (e) {
    var b = e.target.closest ? e.target.closest(".langsw button") : null;
    if (b && b.dataset.lang) { apply(b.dataset.lang); }
  });
})();
