CREATE OR REPLACE VIEW public.vw_runner_status AS
SELECT 
    id AS runner_id,
    name,
    status,
    last_heartbeat,
    CASE 
        WHEN last_heartbeat > NOW() - INTERVAL '5 minutes' THEN 'ACTIVE'
        ELSE 'DISCONNECTED'
    END AS connection_health
FROM public.runners;