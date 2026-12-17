package com.gruntoneer.fibresurvey;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.util.Base64;
import android.webkit.JavascriptInterface;

import com.getcapacitor.BridgeActivity;

import org.json.JSONObject;

import java.io.OutputStream;

public class MainActivity extends BridgeActivity {
    private static final int REQUEST_BACKUP_FOLDER = 7402;
    private static final int REQUEST_SAVE_FILE = 7403;
    private byte[] pendingFileBytes;
    private String pendingFileMime = "application/octet-stream";
    private static final String PREFS = "fibre_survey_backup";
    private static final String PREF_URI = "tree_uri";
    private static final String PREF_NAME = "tree_name";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getBridge().getWebView().addJavascriptInterface(new BackupBridge(), "AndroidDriveFolder");
    }

    private final class BackupBridge {
        @JavascriptInterface
        public void chooseFolder() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
                startActivityForResult(intent, REQUEST_BACKUP_FOLDER);
            });
        }

        @JavascriptInterface
        public String saveFile(String fileName, String mimeType, String base64) {
            try {
                pendingFileBytes = Base64.decode(base64, Base64.DEFAULT);
                pendingFileMime = mimeType == null ? "application/octet-stream" : mimeType;
                runOnUiThread(() -> {
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType(pendingFileMime);
                    intent.putExtra(Intent.EXTRA_TITLE, fileName);
                    startActivityForResult(intent, REQUEST_SAVE_FILE);
                });
                return "PENDING";
            } catch (Exception e) {
                pendingFileBytes = null;
                return "ERROR: " + (e.getMessage() == null ? "Could not prepare file" : e.getMessage());
            }
        }

        @JavascriptInterface
        public String getSavedFolder() {
            SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
            String uri = p.getString(PREF_URI, null);
            if (uri == null) return "";
            try {
                JSONObject value = new JSONObject();
                value.put("uri", uri);
                value.put("name", p.getString(PREF_NAME, "Selected folder"));
                return value.toString();
            } catch (Exception ignored) {
                return "";
            }
        }

        @JavascriptInterface
        public String saveBackup(String fileName, String base64) {
            try {
                SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
                String saved = p.getString(PREF_URI, null);
                if (saved == null) return "ERROR: Choose a backup folder first";
                Uri treeUri = Uri.parse(saved);
                ContentResolver resolver = getContentResolver();
                String rootId = DocumentsContract.getTreeDocumentId(treeUri);
                Uri parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootId);

                Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, rootId);
                Cursor cursor = resolver.query(children,
                        new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                                DocumentsContract.Document.COLUMN_DISPLAY_NAME},
                        null, null, null);
                if (cursor != null) {
                    try {
                        while (cursor.moveToNext()) {
                            String existingName = cursor.getString(1);
                            if (fileName.equals(existingName)) {
                                Uri oldFile = DocumentsContract.buildDocumentUriUsingTree(
                                        treeUri, cursor.getString(0));
                                DocumentsContract.deleteDocument(resolver, oldFile);
                                break;
                            }
                        }
                    } finally {
                        cursor.close();
                    }
                }

                Uri target = DocumentsContract.createDocument(
                        resolver, parent, "application/json", fileName);
                if (target == null) return "ERROR: The selected provider did not create the backup file";
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                try (OutputStream out = resolver.openOutputStream(target, "w")) {
                    if (out == null) return "ERROR: Could not open the backup file for writing";
                    out.write(bytes);
                    out.flush();
                }
                return "OK";
            } catch (Exception e) {
                String message = e.getMessage();
                return "ERROR: " + (message == null ? e.getClass().getSimpleName() : message);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SAVE_FILE) {
            try {
                if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                    pendingFileBytes = null;
                    getBridge().getWebView().post(() -> getBridge().getWebView().evaluateJavascript(
                            "window.onNativeFileSaved && window.onNativeFileSaved(false,'Save cancelled');", null));
                    return;
                }
                Uri target = data.getData();
                try (OutputStream out = getContentResolver().openOutputStream(target, "w")) {
                    if (out == null) throw new IllegalStateException("Could not open selected destination");
                    out.write(pendingFileBytes);
                    out.flush();
                }
                pendingFileBytes = null;
                getBridge().getWebView().post(() -> getBridge().getWebView().evaluateJavascript(
                        "window.onNativeFileSaved && window.onNativeFileSaved(true,'File saved');", null));
            } catch (Exception e) {
                pendingFileBytes = null;
                final String message = e.getMessage() == null ? "File save failed" : e.getMessage();
                getBridge().getWebView().post(() -> getBridge().getWebView().evaluateJavascript(
                        "window.onNativeFileSaved && window.onNativeFileSaved(false," + JSONObject.quote(message) + ");", null));
            }
            return;
        }
        if (requestCode != REQUEST_BACKUP_FOLDER || resultCode != Activity.RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        try {
            int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            getContentResolver().takePersistableUriPermission(uri, flags);
            String name = "Selected folder";
            Cursor cursor = getContentResolver().query(uri,
                    new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},
                    null, null, null);
            if (cursor != null) {
                try {
                    if (cursor.moveToFirst()) {
                        String value = cursor.getString(0);
                        if (value != null && !value.isEmpty()) name = value;
                    }
                } finally {
                    cursor.close();
                }
            }
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString(PREF_URI, uri.toString())
                    .putString(PREF_NAME, name)
                    .apply();
            final String selectedName = name;
            getBridge().getWebView().post(() -> getBridge().getWebView().evaluateJavascript(
                    "window.onDriveFolderChosen && window.onDriveFolderChosen("
                            + JSONObject.quote(uri.toString()) + "," + JSONObject.quote(selectedName) + ");",
                    null));
        } catch (Exception ignored) {
            getBridge().getWebView().post(() -> getBridge().getWebView().evaluateJavascript(
                    "alert('Android could not retain access to that folder. Please choose it again.');",
                    null));
        }
    }
}
