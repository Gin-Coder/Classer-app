package com.classer.djing.data

import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class FileOperationResult(
    val success: Boolean,
    val filesProcessed: Int,
    val filesMoved: Int,
    val errors: List<String>
)

class FileAnalyzer(private val tagManager: TagManager) {
    
    // Utiliser le chemin public pour Music (généralement /storage/emulated/0/Music)
    private val musicBasePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
    
    suspend fun analyzeAndOrganize(): FileOperationResult = withContext(Dispatchers.IO) {
        val tags = tagManager.getTags()
        val filesProcessed = mutableListOf<File>()
        val filesMoved = mutableListOf<File>()
        val errors = mutableListOf<String>()
        
        try {
            // Assurez-vous que le dossier Music existe
            if (!musicBasePath.exists()) {
                musicBasePath.mkdirs()
            }
            
            // Parcourir le stockage pour trouver les fichiers avec tags
            val storageRoot = Environment.getExternalStorageDirectory()
            scanDirectory(storageRoot, tags, filesProcessed, filesMoved, errors)
            
            FileOperationResult(
                success = errors.isEmpty(),
                filesProcessed = filesProcessed.size,
                filesMoved = filesMoved.size,
                errors = errors
            )
        } catch (e: Exception) {
            errors.add("Erreur lors de l'analyse: ${e.message}")
            FileOperationResult(
                success = false,
                filesProcessed = filesProcessed.size,
                filesMoved = filesMoved.size,
                errors = errors
            )
        }
    }
    
    private fun scanDirectory(
        directory: File,
        tags: Set<String>,
        filesProcessed: MutableList<File>,
        filesMoved: MutableList<File>,
        errors: MutableList<String>
    ) {
        try {
            if (!directory.exists() || !directory.isDirectory) {
                return
            }
            
            // Ignorer certains dossiers système
            val ignoredDirs = setOf(
                "Android", "DCIM", "Pictures", "Movies", "Download",
                "Music", ".android", ".cache", "alarms", "notifications", "ringtones"
            )
            
            if (ignoredDirs.contains(directory.name)) {
                return
            }
            
            val files = directory.listFiles() ?: return
            
            for (file in files) {
                if (file.isDirectory) {
                    // Récursion pour les sous-dossiers
                    scanDirectory(file, tags, filesProcessed, filesMoved, errors)
                } else {
                    // Vérifier si le fichier commence par un tag
                    val fileName = file.name
                    // Trouver le tag correspondant (insensible à la casse)
                    val matchingTag = tags.firstOrNull { tag ->
                        fileName.startsWith(tag, ignoreCase = true)
                    }
                    if (matchingTag != null) {
                        filesProcessed.add(file)
                        // Extraire le préfixe réel du fichier pour le supprimer correctement
                        val actualPrefix = fileName.substring(0, matchingTag.length)
                        if (processFile(file, actualPrefix, matchingTag, errors)) {
                            filesMoved.add(file)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            errors.add("Erreur dans ${directory.path}: ${e.message}")
        }
    }
    
    private fun processFile(file: File, actualPrefix: String, tag: String, errors: MutableList<String>): Boolean {
        try {
            // Créer le dossier de destination si nécessaire (utiliser le tag original sans underscore)
            val destinationFolder = File(musicBasePath, tag.removeSuffix("_"))
            if (!destinationFolder.exists()) {
                destinationFolder.mkdirs()
            }
            
            // Nouveau nom de fichier sans le préfixe réel
            val fileName = file.name
            val newFileName = fileName.removePrefix(actualPrefix)
            val destinationFile = File(destinationFolder, newFileName)
            
            // Vérifier si le fichier de destination existe déjà
            if (destinationFile.exists()) {
                // Ajouter un suffixe pour éviter les conflits
                val nameWithoutExt = newFileName.substringBeforeLast(".")
                val extension = newFileName.substringAfterLast(".", "")
                var counter = 1
                var uniqueFile = destinationFile
                while (uniqueFile.exists()) {
                    val newName = if (extension.isNotEmpty()) {
                        "$nameWithoutExt($counter).$extension"
                    } else {
                        "$nameWithoutExt($counter)"
                    }
                    uniqueFile = File(destinationFolder, newName)
                    counter++
                }
                destinationFile.delete()
            }
            
            // Déplacer et renommer le fichier
            val moved = file.renameTo(destinationFile)
            
            if (!moved) {
                // Si renameTo échoue, essayer de copier puis supprimer
                file.copyTo(destinationFile, overwrite = true)
                file.delete()
            }
            
            return true
        } catch (e: Exception) {
            errors.add("Erreur lors du traitement de ${file.name}: ${e.message}")
            return false
        }
    }
}

