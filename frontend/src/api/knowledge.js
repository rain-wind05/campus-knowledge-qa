const BASE = '/api'

async function request(path, options = {}) {
  const res = await fetch(BASE + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  })
  if (!res.ok) {
    throw new Error(`请求失败 (${res.status})`)
  }
  return res.json()
}

export function searchKnowledge(query, { category = '', limit = 5 } = {}) {
  return request('/search?limit=' + limit, {
    method: 'POST',
    body: JSON.stringify({ query, category })
  })
}

export function fetchCategories() {
  return request('/categories')
}
