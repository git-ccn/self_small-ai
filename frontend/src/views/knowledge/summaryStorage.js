/**
 * 知识总结 — 仅内置条目（sum-*）的本地覆盖与隐藏；用户创作条目已存数据库，不再使用 localStorage。
 */
const OVERRIDES_KEY = 'knowledge-summary-builtin-overrides'
const HIDDEN_KEY = 'knowledge-summary-builtin-hidden-ids'

/** 内置总结条目的编辑覆盖：{ [id]: { title, content } } */
export function loadSummaryBuiltinOverrides() {
  try {
    const raw = localStorage.getItem(OVERRIDES_KEY)
    if (!raw) return {}
    const data = JSON.parse(raw)
    return data && typeof data === 'object' && !Array.isArray(data) ? data : {}
  } catch {
    return {}
  }
}

export function saveSummaryBuiltinOverrides(map) {
  localStorage.setItem(OVERRIDES_KEY, JSON.stringify(map))
}

/** 被用户删除（隐藏）的内置条目 id 列表 */
export function loadHiddenBuiltinSummaryIds() {
  try {
    const raw = localStorage.getItem(HIDDEN_KEY)
    if (!raw) return []
    const data = JSON.parse(raw)
    return Array.isArray(data) ? data : []
  } catch {
    return []
  }
}

export function saveHiddenBuiltinSummaryIds(ids) {
  localStorage.setItem(HIDDEN_KEY, JSON.stringify(ids))
}
