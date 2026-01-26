import { create } from 'zustand';
import { User, Workspace } from '../types';

// 应用状态接口
interface AppState {
  // 用户状态
  user: User | null;
  isAuthenticated: boolean;
  
  // 工作空间状态
  currentWorkspace: Workspace | null;
  workspaces: Workspace[];
  
  // UI状态
  sidebarCollapsed: boolean;
  theme: 'light' | 'dark';
  
  // Actions
  setUser: (user: User | null) => void;
  setCurrentWorkspace: (workspace: Workspace | null) => void;
  setWorkspaces: (workspaces: Workspace[]) => void;
  toggleSidebar: () => void;
  setSidebarCollapsed: (collapsed: boolean) => void;
  setTheme: (theme: 'light' | 'dark') => void;
  logout: () => void;
}

// 创建应用状态store
export const useAppStore = create<AppState>((set, get) => ({
  // 初始状态
  user: null,
  isAuthenticated: false,
  currentWorkspace: null,
  workspaces: [],
  sidebarCollapsed: false,
  theme: 'light',
  
  // Actions
  setUser: (user) => set({ 
    user, 
    isAuthenticated: !!user 
  }),
  
  setCurrentWorkspace: (workspace) => set({ 
    currentWorkspace: workspace 
  }),
  
  setWorkspaces: (workspaces) => set({ 
    workspaces 
  }),
  
  toggleSidebar: () => set((state) => ({ 
    sidebarCollapsed: !state.sidebarCollapsed 
  })),
  
  setSidebarCollapsed: (collapsed) => set({ 
    sidebarCollapsed: collapsed 
  }),
  
  setTheme: (theme) => set({ 
    theme 
  }),
  
  logout: () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    set({
      user: null,
      isAuthenticated: false,
      currentWorkspace: null,
      workspaces: [],
    });
  },
}));

// SQL编辑器状态
interface SqlEditorState {
  // 编辑器状态
  sqlContent: string;
  selectedSessionCluster: string | null;
  isExecuting: boolean;
  executionResult: any;
  
  // 草稿管理
  currentDraft: any;
  drafts: any[];
  
  // Actions
  setSqlContent: (content: string) => void;
  setSelectedSessionCluster: (clusterId: string | null) => void;
  setIsExecuting: (executing: boolean) => void;
  setExecutionResult: (result: any) => void;
  setCurrentDraft: (draft: any) => void;
  setDrafts: (drafts: any[]) => void;
}

export const useSqlEditorStore = create<SqlEditorState>((set) => ({
  // 初始状态
  sqlContent: '',
  selectedSessionCluster: null,
  isExecuting: false,
  executionResult: null,
  currentDraft: null,
  drafts: [],
  
  // Actions
  setSqlContent: (content) => set({ sqlContent: content }),
  setSelectedSessionCluster: (clusterId) => set({ selectedSessionCluster: clusterId }),
  setIsExecuting: (executing) => set({ isExecuting: executing }),
  setExecutionResult: (result) => set({ executionResult: result }),
  setCurrentDraft: (draft) => set({ currentDraft: draft }),
  setDrafts: (drafts) => set({ drafts }),
}));