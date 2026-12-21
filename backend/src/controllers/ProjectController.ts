// ============================================================
// NEX IDE - ProjectController
// ============================================================

import { Response } from 'express';
import { supabase } from '../services/Services.js';
import { AuthenticatedRequest } from '../middlewares/Middlewares.js';
import { logger, isValidPackageName, CONSTANTS } from '../utils/Utils.js';

export async function listProjects(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('projects')
    .select('*')
    .eq('owner_id', userId)
    .order('updated_at', { ascending: false });

  if (error) {
    logger.error('listProjects failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ projects: data ?? [] });
}

export async function getProject(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('projects')
    .select('*')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (error || !data) {
    return res.status(404).json({ error: 'Project not found' });
  }

  res.json({ project: data });
}

export async function createProject(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { name, description, package_name, project_type } = req.body;

  if (!name || name.length > CONSTANTS.MAX_PROJECT_NAME_LENGTH) {
    return res.status(400).json({ error: 'Invalid project name' });
  }

  const pkgName =
    package_name ?? `com.nexide.${name.toLowerCase().replace(/\s+/g, '')}`;

  if (!isValidPackageName(pkgName)) {
    return res.status(400).json({ error: 'Invalid package name' });
  }

  const { data, error } = await supabase
    .from('projects')
    .insert({
      owner_id: userId,
      name,
      description: description ?? null,
      package_name: pkgName,
      project_type: project_type ?? 'COMPOSE_APP',
    })
    .select()
    .single();

  if (error) {
    logger.error('createProject failed', error);
    return res.status(500).json({ error: error.message });
  }

  // Crée les fichiers de base du template
  await createBaseTemplateFiles(data.id, pkgName);

  res.status(201).json({ project: data });
}

async function createBaseTemplateFiles(projectId: string, packageName: string) {
  const files = [
    {
      file_path: 'app/src/main/java/com/example/MainActivity.kt',
      content: `package ${packageName}

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Hello from NEX IDE!")
                }
            }
        }
    }
}
`,
      is_directory: false,
    },
    {
      file_path: 'app/build.gradle.kts',
      content: `plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "${packageName}"
    compileSdk = 34

    defaultConfig {
        applicationId = "${packageName}"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.compose.material3:material3:1.2.1")
    implementation("androidx.compose.ui:ui:1.6.7")
}
`,
      is_directory: false,
    },
    {
      file_path: 'settings.gradle.kts',
      content: `pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MyApp"
include(":app")
`,
      is_directory: false,
    },
    {
      file_path: 'gradle.properties',
      content: `org.gradle.jvmargs=-Xmx2048m
android.useAndroidX=true
kotlin.code.style=official
`,
      is_directory: false,
    },
  ];

  for (const file of files) {
    await supabase.from('project_files').insert({
      project_id: projectId,
      file_path: file.file_path,
      content: file.content,
      is_directory: file.is_directory,
    });
  }
}

export async function updateProject(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { name, description, package_name } = req.body;

  const { data, error } = await supabase
    .from('projects')
    .update({ name, description, package_name })
    .eq('id', projectId)
    .eq('owner_id', userId)
    .select()
    .single();

  if (error) {
    logger.error('updateProject failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ project: data });
}

export async function deleteProject(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { error } = await supabase
    .from('projects')
    .delete()
    .eq('id', projectId)
    .eq('owner_id', userId);

  if (error) {
    logger.error('deleteProject failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ success: true });
}
