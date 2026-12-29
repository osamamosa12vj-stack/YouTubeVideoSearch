package com.example.youtubevideosearch;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText etSearch;
    private Button btnSearch;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;

    private ArrayList<Video> videoList;
    private VideoAdapter videoAdapter;

    private ExecutorService executorService;
    private Handler mainHandler;

    private static final String API_KEY =
            "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        progressBar = findViewById(R.id.progressBar);
        recyclerView = findViewById(R.id.recyclerView);

        videoList = new ArrayList<>();

        videoAdapter = new VideoAdapter(videoList);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerView.setAdapter(videoAdapter);

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        btnSearch.setOnClickListener(v -> searchVideos());

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchVideos();
                return true;
            }
            return false;
        });
    }

    private void searchVideos() {

        String query = etSearch.getText().toString().trim();

        if (query.isEmpty()) {
            etSearch.setError("Please enter a search term");
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnSearch.setEnabled(false);

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {

                String encodedQuery = URLEncoder.encode(query, "UTF-8");

                String apiUrl =
                        "https://www.googleapis.com/youtube/v3/search"
                                + "?part=snippet"
                                + "&type=video"
                                + "&q=" + encodedQuery
                                + "&maxResults=10"
                                + "&key=" + API_KEY;

                URL url = new URL(apiUrl);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                if (inputStream == null) {
                    throw new Exception("Unable to connect to YouTube API");
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream)
                );

                StringBuilder response = new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                inputStream.close();

                if (responseCode != 200) {
                    throw new Exception("API Error: " + responseCode);
                }

                JSONObject jsonObject =
                        new JSONObject(response.toString());

                JSONArray items = jsonObject.getJSONArray("items");

                ArrayList<Video> results = new ArrayList<>();

                for (int i = 0; i < items.length(); i++) {

                    JSONObject item = items.getJSONObject(i);

                    JSONObject id = item.getJSONObject("id");

                    JSONObject snippet =
                            item.getJSONObject("snippet");

                    String videoId = id.getString("videoId");

                    String title = snippet.getString("title");

                    String description =
                            snippet.getString("description");

                    String publishTime =
                            snippet.getString("publishedAt");

                    String channelTitle =
                            snippet.getString("channelTitle");

                    JSONObject thumbnails =
                            snippet.getJSONObject("thumbnails");

                    String thumbnailUrl;

                    if (thumbnails.has("high")) {
                        thumbnailUrl = thumbnails
                                .getJSONObject("high")
                                .getString("url");
                    } else if (thumbnails.has("medium")) {
                        thumbnailUrl = thumbnails
                                .getJSONObject("medium")
                                .getString("url");
                    } else {
                        thumbnailUrl = thumbnails
                                .getJSONObject("default")
                                .getString("url");
                    }

                    Video video = new Video(
                            videoId,
                            title,
                            description,
                            publishTime,
                            channelTitle,
                            thumbnailUrl
                    );

                    results.add(video);
                }

                mainHandler.post(() -> {

                    progressBar.setVisibility(ProgressBar.GONE);
                    btnSearch.setEnabled(true);

                    videoList.clear();
                    videoList.addAll(results);

                    videoAdapter.notifyDataSetChanged();

                    if (results.isEmpty()) {
                        Toast.makeText(
                                this,
                                "No videos found",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                });

            } catch (Exception e) {

                mainHandler.post(() -> {

                    progressBar.setVisibility(ProgressBar.GONE);
                    btnSearch.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

            }

        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        executorService.shutdownNow();
    }
}