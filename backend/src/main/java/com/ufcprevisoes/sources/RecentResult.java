package com.ufcprevisoes.sources;

/** Uma luta recente do lutador. result: W, L, D ou NC. date: AAAA-MM-DD. */
public record RecentResult(String result, String opponent, String method, String date) {
}
