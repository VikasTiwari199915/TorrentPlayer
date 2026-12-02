package com.vikas.torrentplayer.api;

import com.vikas.torrentplayer.api.models.github.GithubRelease;

import org.junit.Test;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static org.junit.Assert.*;

public class GitHubApiServiceTest {
    @Test
    public void latestReleaseCanExposeAnUpdateMissingFromTheList() throws Exception {
        String latest = "{\"tag_name\":\"v1.4.6\",\"draft\":false,\"prerelease\":false,"
                + "\"assets\":[{\"name\":\"torrentplayer-app-1.4.6.apk\","
                + "\"content_type\":\"application/vnd.android.package-archive\","
                + "\"browser_download_url\":\"https://github.com/example/app/releases/download/v1.4.6/app.apk\"}]}";
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(chain -> {
            String path = chain.request().url().encodedPath();
            assertTrue(path.equals("/repos/example/app/releases/latest")
                    || path.equals("/repos/example/app/releases"));
            String body = path.endsWith("/latest") ? latest : "[{\"tag_name\":\"v1.4.5\"}]";
            return new Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                    .code(200).message("OK")
                    .body(ResponseBody.create(MediaType.get("application/json"), body)).build();
        }).build();
        GitHubApiService api = new Retrofit.Builder().baseUrl("https://api.github.com/")
                .client(client).addConverterFactory(GsonConverterFactory.create()).build()
                .create(GitHubApiService.class);

        assertEquals("v1.4.5", api.getReleases("example", "app").execute().body().get(0).getTagName());
        GithubRelease release = api.getLatestRelease("example", "app").execute().body();
        assertNotNull(release);
        assertEquals("v1.4.6", release.getTagName());
        assertFalse(release.isDraft());
        assertFalse(release.isPrerelease());
        assertEquals("torrentplayer-app-1.4.6.apk", release.getAssets().get(0).getName());
        assertNotNull(release.getAssets().get(0).getBrowserDownloadUrl());
    }
}
