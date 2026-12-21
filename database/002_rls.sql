-- ============================================================
-- NEX IDE - 002_rls.sql
-- RLS sur les 25 tables + toutes les policies
-- ============================================================

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.devices ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.projects ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.project_files ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.project_versions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.sync_operations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.builds ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.build_steps ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.build_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.build_artifacts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.signing_keys ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.runners ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.runner_tasks ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.git_connections ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.dependency_scans ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.project_templates ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.device_tests ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.debug_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.audit_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.artifact_retention_policies ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.project_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.sync_conflicts ENABLE ROW LEVEL SECURITY;

-- PROFILES
CREATE POLICY "Public profiles are viewable by everyone." ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Users can update own profile." ON public.profiles FOR UPDATE USING (auth.uid() = id);

-- DEVICES
CREATE POLICY "Users can manage own devices" ON public.devices FOR ALL USING (auth.uid() = user_id);

-- SESSIONS
CREATE POLICY "Users can manage own sessions" ON public.user_sessions FOR ALL USING (auth.uid() = user_id);

-- SETTINGS
CREATE POLICY "Users can manage own settings" ON public.user_settings FOR ALL USING (auth.uid() = user_id);

-- PROJECTS
CREATE POLICY "Users can manage own projects" ON public.projects FOR ALL USING (auth.uid() = owner_id);

-- PROJECT FILES
CREATE POLICY "Users can manage files of own projects" ON public.project_files FOR ALL USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = project_files.project_id AND owner_id = auth.uid())
);

-- VERSIONS (lecture seule)
CREATE POLICY "Users can view versions of own projects" ON public.project_versions FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = project_versions.project_id AND owner_id = auth.uid())
);

-- SYNC OPERATIONS
CREATE POLICY "Users can manage sync ops of own projects" ON public.sync_operations FOR ALL USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = sync_operations.project_id AND owner_id = auth.uid())
);

-- BUILDS
CREATE POLICY "Users can view builds of own projects" ON public.builds FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = builds.project_id AND owner_id = auth.uid())
);
CREATE POLICY "Users can create builds of own projects" ON public.builds FOR INSERT WITH CHECK (
    EXISTS (SELECT 1 FROM public.projects WHERE id = builds.project_id AND owner_id = auth.uid())
    AND triggered_by = auth.uid()
);
CREATE POLICY "Users can cancel own builds" ON public.builds FOR UPDATE USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = builds.project_id AND owner_id = auth.uid())
    AND status IN ('QUEUED', 'PREPARING', 'BUILDING')
) WITH CHECK (status = 'CANCELLED');

-- BUILD STEPS
CREATE POLICY "Users can view build steps of own builds" ON public.build_steps FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = build_steps.build_id AND projects.owner_id = auth.uid())
);

-- BUILD LOGS
CREATE POLICY "Users can view logs of own builds" ON public.build_logs FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = build_logs.build_id AND projects.owner_id = auth.uid())
);

-- BUILD ARTIFACTS
CREATE POLICY "Users can view artifacts of own builds" ON public.build_artifacts FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = build_artifacts.build_id AND projects.owner_id = auth.uid())
);

-- SIGNING KEYS
CREATE POLICY "Users can manage own signing keys" ON public.signing_keys FOR ALL USING (auth.uid() = owner_id);

-- RUNNERS
CREATE POLICY "Users can view own runners" ON public.runners FOR SELECT USING (auth.uid() = owner_id);

-- RUNNER TASKS
CREATE POLICY "Users can view tasks of own builds" ON public.runner_tasks FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = runner_tasks.build_id AND projects.owner_id = auth.uid())
);

-- GIT
CREATE POLICY "Users can manage own git connections" ON public.git_connections FOR ALL USING (auth.uid() = user_id);

-- DEPENDENCY SCANS
CREATE POLICY "Users can view scans of own projects" ON public.dependency_scans FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = dependency_scans.project_id AND owner_id = auth.uid())
);

-- TEMPLATES (public)
CREATE POLICY "Anyone can view templates" ON public.project_templates FOR SELECT USING (true);

-- DEVICE TESTS
CREATE POLICY "Users can view tests of own builds" ON public.device_tests FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = device_tests.build_id AND projects.owner_id = auth.uid())
);

-- DEBUG SESSIONS
CREATE POLICY "Users can view debug sessions of own builds" ON public.debug_sessions FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = debug_sessions.build_id AND projects.owner_id = auth.uid())
);
CREATE POLICY "Users can start debug sessions on own builds" ON public.debug_sessions FOR INSERT WITH CHECK (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = debug_sessions.build_id AND projects.owner_id = auth.uid())
    AND status = 'ACTIVE'
);
CREATE POLICY "Users can end own debug sessions" ON public.debug_sessions FOR UPDATE USING (
    EXISTS (SELECT 1 FROM public.builds JOIN public.projects ON builds.project_id = projects.id WHERE builds.id = debug_sessions.build_id AND projects.owner_id = auth.uid())
) WITH CHECK (status = 'ENDED');

-- NOTIFICATIONS
CREATE POLICY "Users can manage own notifications" ON public.notifications FOR ALL USING (auth.uid() = user_id);

-- AUDIT
CREATE POLICY "Users can view own audit events" ON public.audit_events FOR SELECT USING (auth.uid() = user_id);

-- RETENTION
CREATE POLICY "Users can manage own retention policies" ON public.artifact_retention_policies FOR ALL USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = artifact_retention_policies.project_id AND owner_id = auth.uid())
);

-- PROJECT MEMBERS
CREATE POLICY "Users can view members of own projects" ON public.project_members FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = project_members.project_id AND owner_id = auth.uid())
);
CREATE POLICY "Owners can manage members" ON public.project_members FOR ALL USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = project_members.project_id AND owner_id = auth.uid())
);

-- SYNC CONFLICTS
CREATE POLICY "Users can view conflicts of own projects" ON public.sync_conflicts FOR SELECT USING (
    EXISTS (SELECT 1 FROM public.projects WHERE id = sync_conflicts.project_id AND owner_id = auth.uid())
);
