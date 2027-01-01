/*
 * Letter Combinations of a Phone Number: digits holds 2-9. Return every string the digits can
 * spell on a phone keypad.
 * Example: digits = "23" -> ["ad","ae","af","bd","be","bf","cd","ce","cf"]
 * n = digits.length(); `ans` = finished strings.
 */
// refer NEETCODE for code & ChatGPT - o3-mini-high
class Solution {
    /*
     * OPTIMAL - backtracking, one digit per level
     * Intuition: use recursion to generate all possible combinations. The digits are the levels
     *   of recursion and the mapped letters are our options,
     *   e.g. 2 is a level, "abc" are its options.
     * Approach:
     *   1. We need a mapping such that 2 -> "abc". Hence, use a String[] (`mapping`).
     *      0 and 1 do not have any letters on the phone, so map them to "".
     *   2. Empty input returns an empty list. Without this check the answer would be [""].
     *   3. `i` is the digit being handled. Try each of its letters, then go to i + 1.
     *   4. This dfs involves strings, so after exploring one path, before we go to the second
     *      path, we need to restore the state. Hence, we need backtracking.
     *   5. We use a StringBuilder (`sb`) to avoid generating too many strings every time we
     *      explore an option.
     *   Java note: `digits.charAt(i) - '0'` turns the digit character into its number.
     * Dry run: digits = "23"   (mapping[2] = "abc", mapping[3] = "def")
     *
     *                          ""
     *   i=0 (2)      /         |         \
     *              "a"        "b"        "c"
     *   i=1 (3)   / | \      / | \      / | \
     *           ad ae af   bd be bf   cd ce cf
     *
     *   First path: sb "" -> "a" -> "ad" (i=2 == n, ADD) -> delete 'd' -> "a" -> "ae" ADD
     *   -> "a" -> "af" ADD -> "a" -> delete 'a' -> "" -> "b" -> "bd" ADD, and so on.
     *
     * TC: O(n * 4^n), each digit maps to at most 4 letters, and building each complete
     *     combination is O(n) as we convert the StringBuilder to a String
     * SC: O(n) auxiliary for the recursion stack and `sb` (`mapping` is a fixed 10 entries);
     *     O(n * 4^n) for the answer
     */
    public List<String> letterCombinations(String digits) {
        List<String> ans = new ArrayList<>();
        if(digits == null || digits.isEmpty()){
            return ans; 
        }

        String[] mapping = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};

        dfs(digits, 0, new StringBuilder(), mapping, ans);
        return ans;
    }

    private void dfs(String digits, int i, StringBuilder sb, String[] mapping, List<String> ans){

        if(i == digits.length()){
            ans.add(sb.toString());
            return;
        }

        String characters = mapping[digits.charAt(i) - '0'];
        for(char c : characters.toCharArray()){
            sb.append(c);
            dfs(digits, i + 1, sb, mapping, ans);
            sb.deleteCharAt(sb.length() - 1);
        }
    }
}
