<template>
  <div class="knowledge-page">
    <el-container class="knowledge-layout">
      <!-- 侧边栏：知识点标题导航 -->
      <el-aside width="220px" class="knowledge-aside">
        <div class="aside-title">{{ currentTitle }}</div>
          <el-menu
          :default-active="activeId"
          class="aside-menu"
          @select="handleSidebarSelect"
        >
          <el-menu-item
            v-for="item in knowledgeList"
            :key="item.id"
            :index="item.id"
            :class="{ 'aside-menu-item-active': activeId === item.id }"
          >
            {{ item.title }}
          </el-menu-item>
        </el-menu>
      </el-aside>
      <!-- 主内容区 -->
      <el-main class="knowledge-main">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <div class="card-header-left">
                <el-icon><Reading /></el-icon>
                <span>{{ currentTitle }}</span>
              </div>
              <el-button
                v-if="isSummary"
                type="primary"
                size="small"
                @click="openCreateDialog"
              >
                创作
              </el-button>
            </div>
          </template>
          <div class="page-content">
            <div
              v-if="knowledgeList.length"
              ref="masonryRoot"
              class="knowledge-masonry"
              :style="{ minHeight: masonryMinHeight + 'px' }"
            >
              <div
                v-for="item in knowledgeList"
                :key="item.id"
                class="knowledge-masonry-item"
                :ref="(el) => setMasonryItemRef(el, item.id)"
                :style="masonryItemStyles[item.id]"
              >
                <el-card
                  :ref="(el) => setCardRef(el, item.id)"
                  :data-knowledge-id="item.id"
                  :class="['knowledge-card', { 'knowledge-card-active': activeId === item.id }]"
                  shadow="hover"
                >
                  <template #header>
                    <div class="knowledge-card-header-row">
                      <div
                        :class="['knowledge-card-title', { 'knowledge-card-title-active': activeId === item.id }]"
                      >
                        {{ item.title }}
                      </div>
                      <div class="knowledge-card-actions" @click.stop>
                        <el-button link type="primary" @click="openDetailDialog(item)">详情</el-button>
                        <template v-if="isSummary">
                          <el-button link type="primary" @click="openEditDialog(item)">
                            <el-icon><EditPen /></el-icon>
                          </el-button>
                          <el-button link type="danger" @click="deleteSummaryItem(item)">
                            <el-icon><Delete /></el-icon>
                          </el-button>
                        </template>
                      </div>
                    </div>
                  </template>
                  <div class="knowledge-card-body-wrap">
                    <div class="knowledge-card-content">
                      <v-md-preview :text="item.content" />
                    </div>
                    <span class="knowledge-card-ellipsis" aria-hidden="true">…</span>
                  </div>
                </el-card>
              </div>
            </div>
            <el-empty v-else :description="isSummary ? '暂无总结内容' : '暂无知识点'" />
          </div>
        </el-card>
      </el-main>
    </el-container>

    <el-dialog
      v-model="createDialogVisible"
      :title="editingItemId ? '编辑知识总结' : '创作知识总结'"
      width="560px"
      destroy-on-close
      append-to-body
      @closed="resetCreateForm"
    >
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="88px">
        <el-form-item label="名称" prop="title">
          <el-input v-model="createForm.title" placeholder="侧栏与卡片标题" maxlength="80" show-word-limit />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="createForm.content"
            type="textarea"
            :rows="14"
            placeholder="支持 Markdown 编写"
            class="create-md-textarea"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button :disabled="submitSaving" @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitSaving" @click="submitSave">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailVisible"
      :title="detailTitle"
      width="min(920px, 92vw)"
      class="knowledge-detail-dialog"
      append-to-body
      destroy-on-close
    >
      <div class="detail-md-wrap">
        <v-md-preview :text="detailContent" />
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createKnowledgeSummary,
  deleteKnowledgeSummary,
  listUserKnowledgeSummaries,
  updateKnowledgeSummary
} from '@/api/knowledge'
import { Delete, EditPen, Reading } from '@element-plus/icons-vue'
import {
  loadHiddenBuiltinSummaryIds,
  loadSummaryBuiltinOverrides,
  saveHiddenBuiltinSummaryIds,
  saveSummaryBuiltinOverrides
} from './summaryStorage.js'

/** 内置总结 id 为 sum-*，其余视为用户总结（走接口与数据库） */
const isBuiltinSummaryId = (id) => typeof id === 'string' && id.startsWith('sum-')

const MASONRY_GAP = 20

function masonryColCount(containerWidth) {
  if (containerWidth < 768) return 1
  if (containerWidth < 1200) return 2
  return 3
}

// 示例数据：后续可改为接口获取，content 支持 Markdown（共 50 条：Vue3 × 25，React × 25）
const KNOWLEDGE_DATA = [
  { id: 'vue3-1', category: 'vue3', title: 'Composition API', content: 'Vue3 引入 **Composition API**，通过 `setup()` 和组合式函数组织逻辑。\n\n- `ref` / `reactive` — 响应式\n- `computed` — 计算属性\n- `watch` — 侦听器' },
  { id: 'vue3-2', category: 'vue3', title: '响应式原理', content: '使用 **Proxy** 替代 `Object.defineProperty`。\n\n可监听数组索引、`length`、属性增删，支持 Map/Set。' },
  { id: 'vue3-3', category: 'vue3', title: 'Teleport', content: '`<Teleport>` 将模板渲染到指定 DOM 节点。\n\n**场景：** 模态框、通知、全屏。' },
  { id: 'vue3-4', category: 'vue3', title: 'ref 与 reactive', content: '`ref` 用于基本类型，`.value` 访问；`reactive` 用于对象。\n\n响应式解构用 `toRefs`。' },
  { id: 'vue3-5', category: 'vue3', title: 'computed 与 watch', content: '`computed` 有缓存，依赖不变不重算；`watch` 可侦听多个源、控制时机。\n\n`watchEffect` 自动收集依赖。' },
  { id: 'vue3-6', category: 'vue3', title: '生命周期钩子', content: 'Options 改为 onXxx：`onMounted`、`onUpdated`、`onUnmounted` 等。\n\n在 `setup()` 中按需注册。' },
  { id: 'vue3-7', category: 'vue3', title: 'provide / inject', content: '祖先 `provide(key, value)`，后代 `inject(key)`。\n\n适合主题、配置、多级传值。' },
  { id: 'vue3-8', category: 'vue3', title: 'v-model 与多个 v-model', content: 'Vue3 支持多个 `v-model`：`v-model:title`、`v-model:visible`。\n\n底层是 `modelValue` + `update:modelValue`。' },
  { id: 'vue3-9', category: 'vue3', title: 'Fragment 与多根节点', content: '单文件组件可有多个根节点，无需包裹一层 div。\n\n便于布局与样式控制。' },
  { id: 'vue3-10', category: 'vue3', title: 'Suspense', content: '`<Suspense>` 配合异步组件，在加载中显示 fallback。\n\n支持 `async setup()`。' },
  { id: 'vue3-11', category: 'vue3', title: '自定义指令', content: '`app.directive(\'focus\', { mounted(el) { el.focus() } })`。\n\n生命周期：created、mounted、updated、unmounted。' },
  { id: 'vue3-12', category: 'vue3', title: 'defineProps / defineEmits', content: '`<script setup>` 中无需导入，直接使用。\n\nTypeScript 可用类型声明 props。' },
  { id: 'vue3-13', category: 'vue3', title: 'defineExpose', content: '子组件用 `defineExpose` 暴露属性或方法，父组件通过 ref 调用。' },
  { id: 'vue3-14', category: 'vue3', title: 'slots 与作用域插槽', content: '`<slot name="xxx">`、`v-slot:xxx="{ row }"`。\n\n插槽内容可访问子组件数据。' },
  { id: 'vue3-15', category: 'vue3', title: 'Vue Router 4', content: '`createRouter`、`createWebHistory`；组合式 API 用 `useRouter()`、`useRoute()`。' },
  { id: 'vue3-16', category: 'vue3', title: 'Pinia 状态管理', content: '无 mutations，直接改 state；支持 TypeScript、DevTools。\n\n`defineStore` 定义 store。' },
  { id: 'vue3-17', category: 'vue3', title: 'shallowRef / shallowReactive', content: '浅层响应式，只追踪根级属性，适合大对象或外部实例。' },
  { id: 'vue3-18', category: 'vue3', title: 'toRef / toRefs', content: '`toRef(obj, \'key\')` 保持与源响应式链接；`toRefs(obj)` 解构不丢响应式。' },
  { id: 'vue3-19', category: 'vue3', title: 'nextTick', content: 'DOM 更新后执行回调：`await nextTick()` 或 `nextTick(cb)`。' },
  { id: 'vue3-20', category: 'vue3', title: 'KeepAlive', content: '`<KeepAlive>` 缓存组件实例，配合 `include`/`exclude`、`max`。' },
  { id: 'vue3-21', category: 'vue3', title: 'Transition / TransitionGroup', content: '`<Transition>` 单元素动画；`<TransitionGroup>` 列表过渡，需指定 `tag`。' },
  { id: 'vue3-22', category: 'vue3', title: '组合式函数', content: '抽离可复用逻辑为 `useXxx()`，返回 ref/reactive 或方法。\n\n类似 React Hooks。' },
  { id: 'vue3-23', category: 'vue3', title: '模板 ref', content: '`ref(null)` 绑定到 DOM 或子组件，渲染后 `.value` 即节点或组件实例。' },
  { id: 'vue3-24', category: 'vue3', title: 'v-memo（3.4+）', content: '缓存子树：`v-memo="[a, b]"`，仅当 a、b 变化时重新渲染。' },
  { id: 'vue3-25', category: 'vue3', title: 'Vue 3.4+  reactivity 优化', content: '响应式系统性能优化，`reactive()` 与 ref 的互通性增强。' },
  { id: 'react-1', category: 'react', title: 'Hooks 基础', content: '**Hooks**（`useState`、`useEffect` 等）让函数组件拥有状态与副作用。\n\n避免 class 与 `this`。' },
  { id: 'react-2', category: 'react', title: '虚拟 DOM 与 Diff', content: '用虚拟 DOM 描述界面，状态变化时 Diff 算出最小变更再更新真实 DOM。' },
  { id: 'react-3', category: 'react', title: '单向数据流', content: '数据经 **props** 向下传递，子组件通过回调通知父组件更新。' },
  { id: 'react-4', category: 'react', title: 'useState', content: '`const [state, setState] = useState(init)`。\n\n更新函数形式可避免闭包陈旧值。' },
  { id: 'react-5', category: 'react', title: 'useEffect', content: '`useEffect(fn, deps)`：deps 为空数组只执行一次；不传则每次渲染后执行。\n\n返回清理函数在卸载或下次 effect 前执行。' },
  { id: 'react-6', category: 'react', title: 'useContext', content: '`const value = useContext(MyContext)` 读取最近 Provider 的值。\n\n配合 `createContext` 使用。' },
  { id: 'react-7', category: 'react', title: 'useRef', content: '`useRef(initial)` 得到可变引用，`.current` 可存 DOM 或任意值，变更不触发重渲染。' },
  { id: 'react-8', category: 'react', title: 'useMemo 与 useCallback', content: '`useMemo` 缓存计算结果；`useCallback` 缓存函数引用，常用于子组件 props。' },
  { id: 'react-9', category: 'react', title: 'useReducer', content: '`const [state, dispatch] = useReducer(reducer, init)`。\n\n适合复杂状态逻辑或与 Redux 类似模式。' },
  { id: 'react-10', category: 'react', title: '自定义 Hooks', content: '以 `use` 开头的函数，内部可调用其他 Hooks，用于复用状态逻辑。' },
  { id: 'react-11', category: 'react', title: 'React.memo', content: '`React.memo(Component)` 对 props 做浅比较，相同则跳过渲染。' },
  { id: 'react-12', category: 'react', title: '条件渲染', content: '`{ condition && <A />}`、`{ condition ? <A /> : <B />}`。\n\n注意 `0` 会被渲染。' },
  { id: 'react-13', category: 'react', title: '列表与 key', content: '列表项必须提供稳定唯一的 `key`，通常用 id。\n\n避免用 index 作为 key（列表会重排时）。' },
  { id: 'react-14', category: 'react', title: '受控与非受控组件', content: '受控：值由 state 控制；非受控：值由 DOM 自身管理，用 ref 取值。' },
  { id: 'react-15', category: 'react', title: '组合与 children', content: '通过 `props.children` 或具名 slot（如 `props.header`）组合组件。' },
  { id: 'react-16', category: 'react', title: '错误边界', content: 'class 组件中 `getDerivedStateFromError` + `componentDidCatch` 捕获子树错误并降级 UI。' },
  { id: 'react-17', category: 'react', title: 'React Router', content: '`BrowserRouter`、`Routes`、`Route`、`useNavigate`、`useParams` 等。' },
  { id: 'react-18', category: 'react', title: 'Strict Mode', content: '`<React.StrictMode>` 在开发时双调部分逻辑，帮助发现副作用问题。' },
  { id: 'react-19', category: 'react', title: '并发特性', content: 'React 18+：`useTransition`、`useDeferredValue`、`startTransition` 等。' },
  { id: 'react-20', category: 'react', title: 'useId', content: '`const id = useId()` 生成服务端与客户端一致的唯一 ID，用于 a11y 或表单。' },
  { id: 'react-21', category: 'react', title: 'useSyncExternalStore', content: '订阅外部数据源（如全局 store），保证并发模式下与外部状态同步。' },
  { id: 'react-22', category: 'react', title: 'useInsertionEffect', content: '在 DOM 变更前同步执行，用于 CSS-in-JS 库注入样式。' },
  { id: 'react-23', category: 'react', title: 'Portals', content: '`createPortal(child, container)` 将子节点渲染到指定 DOM 容器。\n\n常用于模态框、抽屉。' },
  { id: 'react-24', category: 'react', title: 'Profiler', content: '`<Profiler id="..." onRender={callback}>` 测量子树渲染耗时。' },
  { id: 'react-25', category: 'react', title: 'Server Components', content: 'React 服务端组件在服务端渲染，减少客户端 bundle，直接访问后端数据。' }
]

// 知识总结：独立一份列表，不按 Vue/React 分栏（路由 query.mode=summary）
const SUMMARY_DATA = [
  { id: 'sum-1', title: '组件范式与逻辑复用', content: '**Vue3** 以组合式 API、`setup` / `<script setup>` 组织逻辑，`ref` / `reactive` / `computed` / `watch` 管理状态，**Composables** 抽离可复用逻辑。\n\n**React** 以函数组件 + **Hooks**（`useState`、`useEffect` 等）表达状态与副作用，自定义 Hook 复用逻辑。二者都倾向「逻辑与视图分层、组合优于继承」。' },
  { id: 'sum-2', title: '响应式、渲染与性能', content: 'Vue3 用 **Proxy** 做深度响应式，配合 `shallowRef` 等控制粒度；`nextTick` 对齐 DOM 更新时机。\n\nReact 用 **虚拟 DOM + Diff** 做最小更新，`React.memo` / `useMemo` / `useCallback` 减少无效渲染；React 18+ 的 **并发** 与 `useTransition` 等可拆分紧急与非紧急更新。' },
  { id: 'sum-3', title: '组件通信与组合', content: 'Vue：**props / emit**、`defineProps` / `defineEmits`、**provide/inject**、插槽与作用域插槽、`defineExpose`。\n\nReact：**props** 单向数据流、`useContext`、**children** 与组合模式；错误边界（class）捕获子树异常，**Portal** 挂载到任意 DOM。' },
  { id: 'sum-4', title: '路由与全局状态', content: '**Vue Router 4** 与 `useRouter` / `useRoute`；全局状态常用 **Pinia**（直接改 state，TS 友好）。\n\n**React Router** 声明式路由与 `useNavigate` / `useParams`；状态可 **Context**、Reducer 或 Redux / Zustand 等，**useSyncExternalStore** 适配外部 store 与并发模式。' },
  { id: 'sum-5', title: '异步、边界与体验', content: 'Vue：**Suspense**、异步组件、`KeepAlive` 缓存、`Transition` 过渡。\n\nReact：**Suspense**（含懒加载）、并发特性、`Strict Mode` 辅助发现副作用问题；服务端有 **React Server Components** 等方向。' },
  { id: 'sum-6', title: '工程化与学习路径', content: 'Vue 侧常见 **Vite + Vue3 + TypeScript + `<script setup>`**；React 侧 **CRA / Vite + TS** 与生态组件库。\n\n学习时可对照：组合式 vs Hooks、响应式 vs 显式 setState/Reducer、模板 vs JSX，再深入各自路由、状态与性能工具链。' }
]

export default {
  name: 'Knowledge',
  components: { Reading, EditPen, Delete },
  setup() {
    const route = useRoute()
    const submitSaving = ref(false)
    const activeId = ref('')
    const cardRefs = ref({})
    const masonryRoot = ref(null)
    const masonryItemEls = {}
    const masonryItemStyles = ref({})
    const masonryMinHeight = ref(0)
    let masonryRaf = null
    let masonryResizeObserver = null

    const userSummaryItems = ref([])
    const summaryOverrides = ref({})
    const hiddenBuiltinIds = ref([])
    const editingItemId = ref(null)
    const detailVisible = ref(false)
    const detailTitle = ref('')
    const detailContent = ref('')

    const openDetailDialog = (item) => {
      detailTitle.value = item.title || '详情'
      detailContent.value = item.content ?? ''
      detailVisible.value = true
    }

    const createDialogVisible = ref(false)
    const createFormRef = ref(null)
    const createForm = ref({ title: '', content: '' })
    const createRules = {
      title: [{ required: true, message: '请填写名称', trigger: 'blur' }],
      content: [
        {
          required: true,
          validator: (_, v, cb) => {
            if (v == null || !String(v).trim()) cb(new Error('请填写 Markdown 内容'))
            else cb()
          },
          trigger: 'blur'
        }
      ]
    }

    const refreshUserSummaryItems = async () => {
      summaryOverrides.value = loadSummaryBuiltinOverrides()
      hiddenBuiltinIds.value = loadHiddenBuiltinSummaryIds()
      if (route.query.mode !== 'summary') {
        userSummaryItems.value = []
        return
      }
      try {
        const res = await listUserKnowledgeSummaries()
        const payload = res?.data
        if (payload?.success && Array.isArray(payload.data)) {
          userSummaryItems.value = payload.data.map((row) => ({
            id: row.id,
            title: row.title,
            content: row.content ?? ''
          }))
        } else {
          userSummaryItems.value = []
        }
      } catch {
        userSummaryItems.value = []
      }
    }

    const currentTab = computed(() =>
      route.query.tab === 'react' ? 'react' : 'vue3'
    )
    const isSummary = computed(() => route.query.mode === 'summary')
    const currentTitle = computed(() => {
      if (isSummary.value) return '知识总结'
      const fw = currentTab.value === 'react' ? 'React' : 'Vue3'
      return `${fw} 知识学习`
    })
    const builtInSummaryList = computed(() => {
      const hidden = new Set(hiddenBuiltinIds.value)
      return SUMMARY_DATA.filter((item) => !hidden.has(item.id)).map((item) => {
        const o = summaryOverrides.value[item.id]
        if (!o) return item
        return {
          ...item,
          title: o.title ?? item.title,
          content: o.content ?? item.content
        }
      })
    })

    const knowledgeList = computed(() => {
      if (isSummary.value) {
        return [...builtInSummaryList.value, ...userSummaryItems.value]
      }
      return KNOWLEDGE_DATA.filter((item) => item.category === currentTab.value)
    })

    const scheduleMasonryLayout = () => {
      if (masonryRaf != null) cancelAnimationFrame(masonryRaf)
      masonryRaf = requestAnimationFrame(() => {
        masonryRaf = null
        runMasonryLayout()
      })
    }

    const runMasonryLayout = () => {
      const root = masonryRoot.value
      const list = knowledgeList.value
      if (!root || !list.length) {
        masonryMinHeight.value = 0
        masonryItemStyles.value = {}
        return
      }
      const w = root.clientWidth
      if (w <= 0) return
      const cols = masonryColCount(w)
      const colW = (w - (cols - 1) * MASONRY_GAP) / cols
      const colHeights = Array(cols).fill(0)
      const nextStyles = {}

      for (const item of list) {
        const el = masonryItemEls[item.id]
        if (!el) continue
        el.style.width = `${colW}px`
      }
      root.offsetHeight

      for (const item of list) {
        const el = masonryItemEls[item.id]
        if (!el) continue
        const h = el.offsetHeight
        let c = 0
        for (let i = 1; i < cols; i++) {
          if (colHeights[i] < colHeights[c]) c = i
        }
        const top = colHeights[c]
        const left = c * (colW + MASONRY_GAP)
        colHeights[c] += h + MASONRY_GAP
        nextStyles[item.id] = {
          position: 'absolute',
          top: `${top}px`,
          left: `${left}px`,
          width: `${colW}px`
        }
      }

      masonryItemStyles.value = nextStyles
      masonryMinHeight.value = colHeights.length ? Math.max(...colHeights) - MASONRY_GAP : 0
    }

    const setMasonryItemRef = (el, id) => {
      if (!masonryResizeObserver) {
        if (!el) delete masonryItemEls[id]
        else masonryItemEls[id] = el
        return
      }
      const prev = masonryItemEls[id]
      if (prev && prev !== el) {
        masonryResizeObserver.unobserve(prev)
        delete masonryItemEls[id]
      }
      if (!el) {
        if (prev) masonryResizeObserver.unobserve(prev)
        delete masonryItemEls[id]
        scheduleMasonryLayout()
        return
      }
      masonryItemEls[id] = el
      masonryResizeObserver.observe(el)
      scheduleMasonryLayout()
    }

    onMounted(() => {
      refreshUserSummaryItems()
      masonryResizeObserver =
        typeof ResizeObserver !== 'undefined' ? new ResizeObserver(scheduleMasonryLayout) : null
      window.addEventListener('resize', scheduleMasonryLayout)
      nextTick(() => {
        if (masonryResizeObserver) {
          if (masonryRoot.value) masonryResizeObserver.observe(masonryRoot.value)
          for (const el of Object.values(masonryItemEls)) {
            masonryResizeObserver.observe(el)
          }
        }
        scheduleMasonryLayout()
      })
    })

    onBeforeUnmount(() => {
      window.removeEventListener('resize', scheduleMasonryLayout)
      if (masonryRaf != null) cancelAnimationFrame(masonryRaf)
      if (masonryResizeObserver) {
        masonryResizeObserver.disconnect()
        masonryResizeObserver = null
      }
    })

    watch(masonryRoot, (el, prev) => {
      if (!masonryResizeObserver) return
      if (prev) masonryResizeObserver.unobserve(prev)
      if (el) masonryResizeObserver.observe(el)
      scheduleMasonryLayout()
    })

    watch(
      () => knowledgeList.value.map((x) => x.id).join('\0'),
      () => nextTick(scheduleMasonryLayout)
    )

    watch(() => route.query.mode, () => {
      refreshUserSummaryItems()
    })

    const openCreateDialog = () => {
      editingItemId.value = null
      createForm.value = { title: '', content: '' }
      createDialogVisible.value = true
    }

    const openEditDialog = (item) => {
      editingItemId.value = item.id
      createForm.value = { title: item.title, content: item.content }
      createDialogVisible.value = true
    }

    const resetCreateForm = () => {
      editingItemId.value = null
      createForm.value = { title: '', content: '' }
      createFormRef.value?.clearValidate?.()
    }

    const submitSave = async () => {
      const form = createFormRef.value
      if (!form) return
      try {
        await form.validate()
      } catch {
        return
      }
      const title = createForm.value.title.trim()
      const content = createForm.value.content.trim()
      const eid = editingItemId.value

      if (eid) {
        if (!isBuiltinSummaryId(eid)) {
          submitSaving.value = true
          try {
            const res = await updateKnowledgeSummary({
              id: eid,
              title,
              content
            })
            const payload = res?.data
            if (!payload?.success) {
              ElMessage.error(payload?.message || '更新失败')
              return
            }
            const data = payload.data
            const next = userSummaryItems.value.map((x) =>
              x.id === eid
                ? {
                    id: data?.id ?? eid,
                    title: data?.title ?? title,
                    content: data?.content ?? content
                  }
                : x
            )
            userSummaryItems.value = next
            createDialogVisible.value = false
            ElMessage.success(payload.message || '已保存')
            activeId.value = eid
            await nextTick()
            await nextTick()
            const el = cardRefs.value[eid]
            el?.$el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
          } catch (err) {
            if (!err.response) {
              ElMessage.error(err.message || '网络异常')
            }
          } finally {
            submitSaving.value = false
          }
          return
        }
        const nextMap = { ...summaryOverrides.value, [eid]: { title, content } }
        summaryOverrides.value = nextMap
        saveSummaryBuiltinOverrides(nextMap)
        createDialogVisible.value = false
        ElMessage.success('已保存')
        activeId.value = eid
        await nextTick()
        await nextTick()
        const el = cardRefs.value[eid]
        el?.$el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
        return
      }

      // 新建：调用后端创建接口（token 由 request 拦截器自动带上）
      submitSaving.value = true
      try {
        const res = await createKnowledgeSummary({
          title,
          content
        })
        const payload = res?.data
        if (!payload?.success) {
          ElMessage.error(payload?.message || '创建失败')
          return
        }
        const data = payload.data
        if (!data?.id) {
          ElMessage.error('返回数据缺少 id')
          return
        }
        createDialogVisible.value = false
        ElMessage.success(payload.message || '已保存')
        await refreshUserSummaryItems()
        activeId.value = data.id
        await nextTick()
        await nextTick()
        const el = cardRefs.value[data.id]
        el?.$el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
      } catch (err) {
        if (!err.response) {
          ElMessage.error(err.message || '网络异常')
        }
      } finally {
        submitSaving.value = false
      }
    }

    const deleteSummaryItem = async (item) => {
      try {
        await ElMessageBox.confirm('确定删除该条总结？', '提示', {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
      } catch {
        return
      }
      if (!isBuiltinSummaryId(item.id)) {
        try {
          const res = await deleteKnowledgeSummary({ id: item.id })
          const payload = res?.data
          if (!payload?.success) {
            ElMessage.error(payload?.message || '删除失败')
            return
          }
          const next = userSummaryItems.value.filter((x) => x.id !== item.id)
          userSummaryItems.value = next
          ElMessage.success(payload.message || '已删除')
        } catch (err) {
          if (!err.response) {
            ElMessage.error(err.message || '网络异常')
          }
        }
        return
      }
      const next = [...new Set([...hiddenBuiltinIds.value, item.id])]
      hiddenBuiltinIds.value = next
      saveHiddenBuiltinSummaryIds(next)
      ElMessage.success('已删除')
    }

    const setCardRef = (el, id) => {
      if (el) cardRefs.value[id] = el
    }

    const handleSidebarSelect = (id) => {
      activeId.value = id
      const el = cardRefs.value[id]
      if (el?.$el) {
        // 让目标卡片平滑滚动至页面顶部
        el.$el.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }
    }

    watch(knowledgeList, (list) => {
      if (!list.length) {
        activeId.value = ''
        return
      }
      if (!list.some((x) => x.id === activeId.value)) {
        activeId.value = list[0].id
      }
    }, { immediate: true })

    return {
      masonryRoot,
      masonryItemStyles,
      masonryMinHeight,
      setMasonryItemRef,
      detailVisible,
      detailTitle,
      detailContent,
      openDetailDialog,
      submitSaving,
      editingItemId,
      isSummary,
      currentTitle,
      knowledgeList,
      activeId,
      setCardRef,
      handleSidebarSelect,
      createDialogVisible,
      createFormRef,
      createForm,
      createRules,
      openCreateDialog,
      openEditDialog,
      resetCreateForm,
      submitSave,
      deleteSummaryItem
    }
  }
}
</script>

<style scoped>
.knowledge-page {
  padding: 20px;
  height: 100%;
}
.knowledge-layout {
  height: 100%;
  align-items: stretch;
}
.knowledge-aside {
  background: var(--el-bg-color-page);
  border-right: 1px solid var(--el-border-color-lighter);
  padding: 16px 0;
}
.aside-title {
  padding: 0 20px 12px;
  font-weight: 600;
  font-size: 15px;
  color: var(--el-text-color-primary);
  border-bottom: 1px solid var(--el-border-color-lighter);
  margin-bottom: 8px;
}
.aside-menu {
  border: none;
  background: transparent;
}
.aside-menu .el-menu-item {
  height: 44px;
  line-height: 44px;
}
.aside-menu .el-menu-item.aside-menu-item-active,
.aside-menu .el-menu-item.is-active {
  font-weight: 700;
  color: var(--el-color-primary) !important;
  background: var(--el-color-primary-light-9) !important;
  border-right: 3px solid var(--el-color-primary);
}
.knowledge-main {
  padding: 20px;
  overflow: auto;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.card-header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}
.create-md-textarea :deep(textarea) {
  font-family: ui-monospace, 'Cascadia Code', 'SF Mono', Consolas, monospace;
  font-size: 13px;
  line-height: 1.5;
}
.page-content {
  padding: 20px 0;
}
/* 横向优先瀑布流：按列表顺序依次放入当前最短列，避免 column-count 的「先填满左列」阅读顺序 */
.knowledge-masonry {
  position: relative;
  width: 100%;
}
.knowledge-masonry-item {
  box-sizing: border-box;
}
.knowledge-card {
  border-radius: 8px;
}
.knowledge-card :deep(.el-card__header) {
  padding: 8px 12px;
}
.knowledge-card :deep(.el-card__body) {
  padding: 8px 12px;
}
.knowledge-card-body-wrap {
  position: relative;
  max-height: 15rem;
  overflow: hidden;
}
.knowledge-card-body-wrap::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 1.25rem;
  background: linear-gradient(
    to bottom,
    transparent,
    var(--el-fill-color-blank)
  );
  pointer-events: none;
}
.knowledge-card-ellipsis {
  position: absolute;
  right: 0;
  bottom: 0;
  padding-left: 2rem;
  font-size: 14px;
  line-height: 1.25rem;
  color: var(--el-text-color-secondary);
  background: linear-gradient(90deg, transparent, var(--el-fill-color-blank) 35%);
  pointer-events: none;
}
.knowledge-card-header-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
}
.knowledge-card-title {
  flex: 1;
  min-width: 0;
  font-weight: 600;
  font-size: 15px;
  color: var(--el-text-color-primary);
}
.knowledge-card-actions {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  margin: -4px -8px -4px 0;
}
.knowledge-card-actions .el-button {
  padding: 4px 6px;
}
.knowledge-card-title-active {
  color: var(--el-color-primary) !important;
  font-weight: 700;
}
.knowledge-card-active {
  border-color: var(--el-color-primary);
  box-shadow: 0 0 0 1px var(--el-color-primary);
}
.knowledge-card-content {
  font-size: 14px;
  line-height: 1.6;
  color: var(--el-text-color-regular);
}
.knowledge-card-content :deep(.v-md-pre-wrapper) {
  font-size: 13px;
}
.knowledge-card-content :deep(.v-md-pre-wrapper pre),
.knowledge-card-content :deep(.v-md-pre-wrapper code) {
  font-size: 12px;
}
.knowledge-card-content :deep(h1),
.knowledge-card-content :deep(h2),
.knowledge-card-content :deep(h3) {
  margin-top: 0.5em;
  margin-bottom: 0.4em;
  font-size: 1em;
}
.knowledge-card-content :deep(p) {
  margin: 0.3em 0;
}
.knowledge-card-content :deep(ul),
.knowledge-card-content :deep(ol) {
  padding-left: 1.2em;
}

.detail-md-wrap {
  max-height: 75vh;
  overflow-y: auto;
  padding-right: 4px;
  font-size: 15px;
  line-height: 1.65;
}
.detail-md-wrap :deep(.v-md-pre-wrapper) {
  font-size: 14px;
}
.detail-md-wrap :deep(.v-md-pre-wrapper pre),
.detail-md-wrap :deep(.v-md-pre-wrapper code) {
  font-size: 13px;
}
</style>
