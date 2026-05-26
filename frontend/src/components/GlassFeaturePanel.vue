<template>
  <section class="feature-glass" aria-label="站点导览">
    <div class="container">
      <div class="glass-panel">
        <article class="feature-cell">
          <div class="feature-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none">
              <path d="M4 8l8-4 8 4v8l-8 4-8-4V8z" stroke="currentColor" stroke-width="1.2" />
              <path d="M12 4v16M4 8l8 4 8-4" stroke="currentColor" stroke-width="1.2" />
            </svg>
          </div>
          <h2>构建工具</h2>
          <p>实验性小工具与开源项目，记录在实验室。</p>
          <RouterLink to="/lab">进入实验室 →</RouterLink>
        </article>
        <article class="feature-cell">
          <div class="feature-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none">
              <path d="M6 4h12v16H6z" stroke="currentColor" stroke-width="1.2" />
              <path d="M9 8h6M9 12h6M9 16h4" stroke="currentColor" stroke-width="1.2" />
            </svg>
          </div>
          <h2>记录思考</h2>
          <p>长文、笔记与技术复盘，沉淀在日志里。</p>
          <RouterLink to="/writing">阅读日志 →</RouterLink>
        </article>
        <article class="feature-cell">
          <div class="feature-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none">
              <path d="M4 12L20 4l-3 16-6-6-7-10z" stroke="currentColor" stroke-width="1.2" />
            </svg>
          </div>
          <h2>发布作品</h2>
          <p>案例研究、设计与代码的交叉点。</p>
          <RouterLink to="/work">查看作品 →</RouterLink>
        </article>
      </div>
      <slot />
    </div>
  </section>
</template>
