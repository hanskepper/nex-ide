CREATE OR REPLACE FUNCTION log_audit_event()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO public.audit_events (user_id, action, resource_type, resource_id)
    VALUES (auth.uid(), TG_OP, TG_TABLE_NAME, NEW.id);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER audit_project_creation
    AFTER INSERT ON public.projects
    FOR EACH ROW EXECUTE PROCEDURE log_audit_event();