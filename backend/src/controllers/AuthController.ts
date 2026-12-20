// ============================================================
// NEX IDE - AuthController
// ============================================================

import { Request, Response } from 'express';
import { supabase } from '../services/Services.js';
import { logger } from '../utils/Utils.js';
import { AuthenticatedRequest } from '../middlewares/Middlewares.js';

export async function getCurrentUser(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('profiles')
    .select('*')
    .eq('id', userId)
    .single();

  if (error) {
    logger.error('getCurrentUser failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ user: data });
}

export async function updateProfile(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { username, full_name, avatar_url, website } = req.body;

  const { data, error } = await supabase
    .from('profiles')
    .update({ username, full_name, avatar_url, website })
    .eq('id', userId)
    .select()
    .single();

  if (error) {
    logger.error('updateProfile failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ user: data });
}

export async function syncUser(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const email = req.userEmail;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('profiles')
    .select('*')
    .eq('id', userId)
    .single();

  if (error && error.code === 'PGRST116') {
    // Profile doesn't exist, create it
    const { data: created, error: createErr } = await supabase
      .from('profiles')
      .insert({
        id: userId,
        username: email?.split('@')[0] ?? `user_${userId.slice(0, 8)}`,
        full_name: email?.split('@')[0] ?? null,
      })
      .select()
      .single();

    if (createErr) {
      logger.error('syncUser create failed', createErr);
      return res.status(500).json({ error: createErr.message });
    }
    return res.json({ user: created });
  }

  if (error) {
    logger.error('syncUser fetch failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ user: data });
}

export async function registerDevice(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { device_name, device_type, push_token } = req.body;
  if (!device_name) {
    return res.status(400).json({ error: 'device_name required' });
  }

  const { data, error } = await supabase
    .from('devices')
    .upsert(
      {
        user_id: userId,
        device_name,
        device_type: device_type ?? 'ANDROID',
        push_token: push_token ?? null,
        last_active: new Date().toISOString(),
      },
      { onConflict: 'user_id,device_name' }
    )
    .select()
    .single();

  if (error) {
    logger.error('registerDevice failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ device: data });
}

export async function getSettings(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('user_settings')
    .select('*')
    .eq('user_id', userId)
    .single();

  if (error && error.code !== 'PGRST116') {
    return res.status(500).json({ error: error.message });
  }

  res.json({
    settings: data ?? {
      user_id: userId,
      theme: 'DARK',
      language: 'en',
      editor_font_size: 14,
      auto_save: true,
    },
  });
}

export async function updateSettings(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { theme, language, editor_font_size, auto_save } = req.body;

  const { data, error } = await supabase
    .from('user_settings')
    .upsert(
      {
        user_id: userId,
        theme,
        language,
        editor_font_size,
        auto_save,
      },
      { onConflict: 'user_id' }
    )
    .select()
    .single();

  if (error) {
    logger.error('updateSettings failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ settings: data });
}
