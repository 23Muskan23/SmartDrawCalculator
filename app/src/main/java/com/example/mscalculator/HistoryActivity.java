package com.example.mscalculator;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    ListView listView;
    File folder;
    List<File> fileList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listView = findViewById(R.id.historyList);

        folder = new File(getExternalFilesDir(null), "drawings");
        if (!folder.exists()) folder.mkdirs();
    }

    // ⭐⭐⭐ THIS IS THE MAGIC ⭐⭐⭐
    @Override
    protected void onResume() {
        super.onResume();
        loadFiles();
    }

    private void loadFiles() {

        File[] files = folder.listFiles();

        if (files == null || files.length == 0) return;

        fileList = Arrays.asList(files);

        // newest first
        Collections.sort(fileList, (f1, f2) ->
                Long.compare(f2.lastModified(), f1.lastModified()));

        String[] names = new String[fileList.size()];
        for (int i = 0; i < fileList.size(); i++) {
            names[i] = fileList.get(i).getName();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.history_item,
                R.id.txtName,
                names
        );

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {

            File selectedFile = fileList.get(position);

            android.content.Intent intent = new android.content.Intent(
                    HistoryActivity.this,
                    ImagePreviewActivity.class
            );

            intent.putExtra("path", selectedFile.getAbsolutePath());
            startActivity(intent);
        });
    }
}
