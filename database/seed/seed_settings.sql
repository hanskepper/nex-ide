INSERT INTO public.user_settings (user_id, theme, language) 
SELECT id, 'DARK', 'en' FROM public.profiles
ON CONFLICT DO NOTHING;