<script setup>
import { ref, onMounted } from 'vue'
import { searchKnowledge, fetchCategories } from './api/knowledge.js'

const query = ref('')
const activeCategory = ref('')
const categories = ref([])
const results = ref([])
const loading = ref(false)
const searched = ref(false)
const error = ref('')

const examples = ['宿舍几点关门', '选课什么时候开始', '校外怎么访问知网', '休学最长多久']

onMounted(async () => {
  try {
    const res = await fetchCategories()
    if (res.code === 0) categories.value = res.data
  } catch (e) {
    error.value = '无法连接后端服务，请确认后端已启动'
  }
})

async function doSearch(question = query.value) {
  const q = (question || '').trim()
  if (!q) return
  query.value = q
  loading.value = true
  error.value = ''
  searched.value = true
  try {
    const res = await searchKnowledge(q, { category: activeCategory.value })
    if (res.code === 0) {
      results.value = res.data
    } else {
      error.value = res.message || '检索失败'
      results.value = []
    }
  } catch (e) {
    error.value = e.message || '检索失败，请稍后再试'
    results.value = []
  } finally {
    loading.value = false
  }
}

function chooseExample(ex) {
  activeCategory.value = ''
  doSearch(ex)
}

function chooseCategory(cat) {
  activeCategory.value = activeCategory.value === cat ? '' : cat
  if (query.value.trim()) doSearch()
}
</script>

<template>
  <div class="page">
    <header class="hero">
      <div class="hero-inner">
        <div class="badge">校园服务 · 智能检索</div>
        <h1>校园知识库问答</h1>
        <p class="subtitle">选课、学籍、宿舍、图书馆——你的校园问题，一搜即得</p>

        <div class="search-box">
          <input
            v-model="query"
            @keyup.enter="doSearch()"
            type="text"
            placeholder="输入你的问题，例如：宿舍几点关门？"
            aria-label="问题输入"
          />
          <button @click="doSearch()" :disabled="loading">
            {{ loading ? '搜索中' : '搜索' }}
          </button>
        </div>

        <div class="examples">
          <span class="examples-label">试试：</span>
          <button v-for="ex in examples" :key="ex" class="chip" @click="chooseExample(ex)">{{ ex }}</button>
        </div>
      </div>
    </header>

    <main class="content">
      <div v-if="categories.length" class="category-bar">
        <button
          class="cat-btn"
          :class="{ active: activeCategory === '' }"
          @click="chooseCategory('')"
        >全部</button>
        <button
          v-for="cat in categories"
          :key="cat"
          class="cat-btn"
          :class="{ active: activeCategory === cat }"
          @click="chooseCategory(cat)"
        >{{ cat }}</button>
      </div>

      <div v-if="error" class="notice error">{{ error }}</div>

      <div v-if="loading" class="state">正在检索知识库…</div>

      <div v-else-if="searched && !loading">
        <div class="result-head" v-if="results.length">
          找到 <strong>{{ results.length }}</strong> 条相关内容
        </div>
        <div v-if="results.length" class="result-list">
          <article v-for="r in results" :key="r.id" class="card">
            <div class="card-top">
              <h2>{{ r.title }}</h2>
              <span class="tag">{{ r.category }}</span>
            </div>
            <p class="question">问：{{ r.question }}</p>
            <p class="answer">{{ r.answer }}</p>
          </article>
        </div>
        <div v-else class="state empty">
          <p>没有找到相关问题</p>
          <p class="hint">换个说法试试，或选择其他分类</p>
        </div>
      </div>

      <div v-else class="state welcome">
        <p>输入问题开始检索，或点击上方的示例问题</p>
      </div>
    </main>

    <footer class="footer">校园知识库问答系统 · 本地检索，答案来自预置知识条目</footer>
  </div>
</template>

<style>
:root {
  --primary: #2563eb;
  --primary-dark: #1d4ed8;
  --bg: #f5f7fa;
  --card: #ffffff;
  --text: #1f2937;
  --muted: #6b7280;
  --border: #e5e7eb;
}
* { box-sizing: border-box; }
body { margin: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif; background: var(--bg); color: var(--text); }
.page { min-height: 100vh; display: flex; flex-direction: column; }
.hero { background: linear-gradient(135deg, #1e40af, #2563eb); color: #fff; padding: 48px 20px 56px; }
.hero-inner { max-width: 720px; margin: 0 auto; text-align: center; }
.badge { display: inline-block; font-size: 12px; padding: 4px 12px; background: rgba(255,255,255,.15); border-radius: 20px; margin-bottom: 16px; }
.hero h1 { margin: 0 0 12px; font-size: 32px; font-weight: 600; }
.subtitle { margin: 0 0 28px; font-size: 15px; opacity: .85; }
.search-box { display: flex; gap: 8px; }
.search-box input { flex: 1; padding: 14px 18px; font-size: 16px; border: none; border-radius: 10px; outline: none; }
.search-box button { padding: 0 28px; font-size: 16px; font-weight: 500; color: #fff; background: #fff; color: var(--primary); border: none; border-radius: 10px; cursor: pointer; }
.search-box button:disabled { opacity: .6; cursor: not-allowed; }
.examples { margin-top: 16px; display: flex; flex-wrap: wrap; gap: 8px; align-items: center; justify-content: center; }
.examples-label { font-size: 13px; opacity: .8; }
.chip { font-size: 13px; padding: 5px 12px; background: rgba(255,255,255,.15); border: 1px solid rgba(255,255,255,.3); color: #fff; border-radius: 16px; cursor: pointer; }
.chip:hover { background: rgba(255,255,255,.25); }
.content { flex: 1; max-width: 720px; width: 100%; margin: 0 auto; padding: 28px 20px 48px; }
.category-bar { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 24px; }
.cat-btn { padding: 7px 16px; font-size: 14px; border: 1px solid var(--border); background: var(--card); color: var(--muted); border-radius: 18px; cursor: pointer; }
.cat-btn.active { background: var(--primary); border-color: var(--primary); color: #fff; }
.notice { padding: 12px 16px; border-radius: 8px; margin-bottom: 16px; font-size: 14px; }
.notice.error { background: #fef2f2; color: #b91c1c; border: 1px solid #fecaca; }
.state { text-align: center; padding: 56px 20px; color: var(--muted); }
.state p { margin: 6px 0; }
.state .hint { font-size: 13px; }
.result-head { font-size: 14px; color: var(--muted); margin-bottom: 14px; }
.result-list { display: flex; flex-direction: column; gap: 14px; }
.card { background: var(--card); border: 1px solid var(--border); border-radius: 12px; padding: 20px; }
.card-top { display: flex; justify-content: space-between; align-items: center; gap: 12px; }
.card h2 { margin: 0; font-size: 17px; font-weight: 600; }
.tag { font-size: 12px; padding: 3px 10px; background: #eff6ff; color: var(--primary); border-radius: 12px; white-space: nowrap; }
.question { font-size: 13px; color: var(--muted); margin: 10px 0 8px; }
.answer { font-size: 14px; line-height: 1.7; margin: 0; }
.footer { text-align: center; padding: 20px; font-size: 12px; color: var(--muted); border-top: 1px solid var(--border); }
</style>
