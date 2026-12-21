// ============================================================
// NEX IDE - Types partagés
// ============================================================

export interface AuthUser {
  id: string;
  email?: string;
  username?: string;
  fullName?: string;
  avatarUrl?: string;
}

export interface Profile {
  id: string;
  username: string | null;
  full_name: string | null;
  avatar_url: string | null;
  website: string | null;
  created_at: string;
  updated_at: string;
}

export interface Device {
  id: string;
  user_id: string;
  device_name: string;
  device_type: 'ANDROID' | 'IOS' | 'WEB' | 'DESKTOP' | null;
  push_token: string | null;
  last_active: string;
  created_at: string;
}

export interface Project {
  id: string;
  owner_id: string;
  name: string;
  description: string | null;
  package_name: string | null;
  project_type: 'ANDROID_APP' | 'ANDROID_LIB' | 'COMPOSE_APP' | null;
  created_at: string;
  updated_at: string;
}

export interface ProjectFile {
  id: string;
  project_id: string;
  file_path: string;
  content: string | null;
  storage_path: string | null;
  is_directory: boolean;
  created_at: string;
  updated_at: string;
}

export type BuildStatus =
  | 'QUEUED'
  | 'PREPARING'
  | 'BUILDING'
  | 'VERIFYING'
  | 'COMPLETED'
  | 'FAILED'
  | 'CANCELLED';

export type BuildType = 'DEBUG' | 'RELEASE' | 'AAB';

export interface Build {
  id: string;
  project_id: string;
  build_type: BuildType | null;
  status: BuildStatus;
  triggered_by: string | null;
  created_at: string;
  completed_at: string | null;
}

export interface BuildStep {
  id: string;
  build_id: string;
  step_name: string;
  status: 'PENDING' | 'RUNNING' | 'SUCCESS' | 'FAILED' | null;
  started_at: string | null;
  completed_at: string | null;
}

export interface BuildLog {
  id: string;
  build_id: string;
  log_level: 'INFO' | 'WARN' | 'ERROR' | null;
  message: string;
  created_at: string;
}

export interface BuildArtifact {
  id: string;
  build_id: string;
  file_name: string;
  file_size: number | null;
  file_hash: string | null;
  storage_path: string;
  created_at: string;
}

export interface SigningKey {
  id: string;
  owner_id: string;
  alias: string;
  keystore_url: string;
  encrypted_password: string;
  certificate_data: Record<string, unknown> | null;
  created_at: string;
}

export interface Runner {
  id: string;
  name: string;
  owner_id: string | null;
  status: 'ONLINE' | 'OFFLINE' | 'BUSY';
  capabilities: Record<string, unknown> | null;
  last_heartbeat: string | null;
  created_at: string;
}

export interface RunnerTask {
  id: string;
  build_id: string;
  runner_id: string | null;
  status: 'QUEUED' | 'RUNNING' | 'COMPLETED' | 'FAILED';
  assigned_at: string | null;
  completed_at: string | null;
}

export interface Notification {
  id: string;
  user_id: string;
  title: string;
  message: string;
  type: 'INFO' | 'SUCCESS' | 'WARNING' | 'ERROR' | null;
  is_read: boolean;
  created_at: string;
}

export interface SyncOperation {
  id: string;
  project_id: string;
  device_id: string | null;
  operation_type: 'CREATE' | 'UPDATE' | 'DELETE' | null;
  file_path: string;
  payload: Record<string, unknown> | null;
  created_at: string;
}

export interface ProjectTemplate {
  id: string;
  name: string;
  description: string | null;
  template_type: string | null;
  source_url: string | null;
  created_at: string;
}

export interface GitConnection {
  id: string;
  user_id: string;
  provider: 'GITHUB' | 'GITLAB' | 'BITBUCKET' | null;
  access_token: string;
  created_at: string;
  updated_at: string;
}

export interface DependencyScan {
  id: string;
  project_id: string;
  dependencies: Record<string, unknown> | null;
  vulnerabilities: Record<string, unknown> | null;
  scanned_at: string;
}

export interface DeviceTest {
  id: string;
  build_id: string;
  device_name: string | null;
  test_status: 'PASSED' | 'FAILED' | 'SKIPPED' | null;
  logs: string | null;
  created_at: string;
}

export interface DebugSession {
  id: string;
  build_id: string;
  status: 'ACTIVE' | 'ENDED' | null;
  started_at: string;
  ended_at: string | null;
}

export interface AuditEvent {
  id: string;
  user_id: string | null;
  action: string;
  resource_type: string;
  resource_id: string | null;
  ip_address: string | null;
  created_at: string;
}

export interface ArtifactRetentionPolicy {
  id: string;
  project_id: string | null;
  retention_days: number;
  created_at: string;
}

export interface ProjectMember {
  id: string;
  project_id: string;
  user_id: string;
  role: 'OWNER' | 'EDITOR' | 'VIEWER';
  created_at: string;
}

export interface SyncConflict {
  id: string;
  project_id: string;
  file_path: string;
  local_version: string | null;
  remote_version: string | null;
  resolved: boolean;
  created_at: string;
}

export interface ApiResponse<T = unknown> {
  data?: T;
  error?: string;
  message?: string;
}

export interface BuildTriggerPayload {
  project_id: string;
  build_type: BuildType;
  signing_key_id?: string;
}

export interface GitHubWorkflowInputs {
  build_id: string;
  project_id: string;
  repo_name: string;
  branch: string;
  build_type: BuildType;
  callback_url: string;
}
