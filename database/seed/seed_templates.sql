INSERT INTO public.project_templates (name, description, template_type, source_url) 
VALUES 
('Kotlin Compose', 'Modern Android app with Jetpack Compose', 'COMPOSE_APP', 'https://github.com/nex-ide/template-compose'),
('Kotlin XML', 'Classic Android app with XML layouts', 'ANDROID_APP', 'https://github.com/nex-ide/template-xml'),
('Java XML', 'Legacy Java Android app with XML layouts', 'ANDROID_APP', 'https://github.com/nex-ide/template-java')
ON CONFLICT DO NOTHING;