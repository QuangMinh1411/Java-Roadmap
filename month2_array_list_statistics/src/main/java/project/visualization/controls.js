(() => {
  const stage = window.ArchifyStoryStage;
  if (!stage) return;
  stage.pause();
  const steps = [...document.querySelectorAll('.stage-step')];
  const bar = document.createElement('nav');
  bar.className = 'lesson-controls';
  bar.setAttribute('aria-label', 'Điều khiển bài học');
  bar.innerHTML = `
    <div class="lesson-heading"><strong>Gradebook · Đọc từng bước</strong>
      <span>Bản gõ lệnh trước MVC/menu · mã nguồn 33e134a</span></div>
    <div class="lesson-actions">
      <button id="lesson-prev" type="button">← Bước trước</button>
      <output id="lesson-progress" aria-live="polite"></output>
      <button id="lesson-next" type="button">Bước tiếp →</button>
      <button id="lesson-restart" type="button">Về đầu</button>
      <a href="domain.html">Quan hệ lớp</a><a href="policies.html">GradingPolicy</a>
      <a href="flow.html">Luồng gọi</a>
    </div>
    <p>Chọn bước bên dưới hoặc dùng hai nút trước/tiếp. Bước 9 và 14 so sánh hai policy.
       Dùng Play để xem tự động, Pause để dừng. Các công cụ xuất hình và video dùng nhãn tiếng Anh.</p>
    <p>Ở bản MVC hiện tại, điều phối và policy thuộc GradebookController, nhập/xuất thuộc ConsoleGradebookView.
       Các đoạn mã giữ phiên bản gõ lệnh cũ để đối chiếu. Bản menu hiện tại xem điểm bằng mục 7, đổi policy bằng mục 10. Xem README của project.</p>`;
  document.body.prepend(bar);
  const style = document.createElement('style');
  style.textContent = `
    body{flex-direction:column;align-items:center;justify-content:flex-start;gap:16px}
    .lesson-controls{width:min(1040px,100%);flex:none;border-radius:12px}
    .lesson-controls{font:14px/1.5 system-ui,sans-serif;padding:16px 24px;background:#f4f7ff;color:#152649;border-bottom:1px solid #d4dff4}
    .lesson-heading{display:flex;gap:12px;align-items:baseline;flex-wrap:wrap}
    .lesson-heading strong{font-size:19px}.lesson-heading span,.lesson-controls p{color:#425577}
    .lesson-actions{display:flex;align-items:center;gap:10px;flex-wrap:wrap;margin-top:12px}
    .lesson-actions button,.lesson-actions a{font:inherit;border:1px solid #bfcee8;border-radius:8px;padding:7px 12px;background:white;color:#153f84;text-decoration:none;cursor:pointer}
    .lesson-actions button:disabled{opacity:.45;cursor:default}
    .lesson-actions output{min-width:105px;text-align:center}
    .lesson-controls p{margin:9px 0 0;max-width:1050px}
    [data-theme="dark"] .lesson-controls{background:#142035;color:#e9f1ff;border-color:#334767}
    [data-theme="dark"] .lesson-heading span,[data-theme="dark"] .lesson-controls p{color:#c5d1e8}
    button:focus-visible,a:focus-visible{outline:3px solid #e4a22c;outline-offset:3px}
    @media(max-width:650px){.lesson-controls{padding:12px}.lesson-heading strong{font-size:17px}}
  `;
  document.head.append(style);
  const previous = document.getElementById('lesson-prev');
  const next = document.getElementById('lesson-next');
  const progress = document.getElementById('lesson-progress');
  function index() {
    const time = stage.state().time;
    return Math.max(0, steps.findLastIndex(button => +button.dataset.stepAt <= time + .03));
  }
  function sync() {
    const current = index();
    progress.textContent = 'Bước ' + (current + 1) + ' / ' + steps.length;
    previous.disabled = current === 0;
    next.disabled = current === steps.length - 1;
  }
  function go(i) {
    stage.pause();
    // Để chuyển cảnh và bảng mã hoàn tất trước khi dừng cho người đọc.
    stage.seek(Math.min(stage.duration, +steps[i].dataset.stepAt + 1.6));
    sync();
  }
  previous.onclick = () => go(Math.max(0, index() - 1));
  next.onclick = () => go(Math.min(steps.length - 1, index() + 1));
  document.getElementById('lesson-restart').onclick = () => go(0);
  steps.forEach((button,i) => button.addEventListener('click', () => go(i)));
  document.addEventListener('keydown', event => {
    if (event.target.closest('input,textarea,select') || event.ctrlKey || event.altKey || event.metaKey) return;
    if (event.key === 'ArrowRight') { event.preventDefault(); next.click(); }
    if (event.key === 'ArrowLeft') { event.preventDefault(); previous.click(); }
  });
  go(0);
  setInterval(sync, 200);
})();
