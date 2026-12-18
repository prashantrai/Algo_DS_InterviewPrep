package Apple;

public class CoinChangeII_518_Medium {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}
	
	/* Interview Script: 
	    Instead of generating every possible combination, I want to reuse 
	    the number of combinations already calculated for smaller amounts.
	
	    I'll maintain a one-dimensional DP array where dp[a] represents 
	    the number of ways to make amount a using the coins processed so far.
	
	    If I'm trying to make amount 4 using coin 2, I need to make the 
	    remaining amount, which is 2. Since I've already calculated the 
	    number of ways to make amount 2, I can add those ways to my 
	    existing count for amount 4.
	
	    This gives me the recurrence dp[a] += dp[a - coin].
	
	    I'll process one denomination at a time to avoid duplicate 
	    combinations and iterate forward to allow unlimited reuse of each coin.
	
	    The solution takes O(N × amount) time and O(amount) space.
	*/
	/*
	 /* 
		dp[a] = dp[a] + dp[a - coin];
		
		Expression	Meaning
		a	        : Amount we are trying to make
		coin        : Coin we are currently considering
		(a - coin)  : Remaining amount after using the coin
		dp[a]	    : Number of existing combinations
		dp[a - coin]: Number of additional combinations we can create by adding the current coin
		
		Or simply:
		Total ways = Existing ways + Newly discovered ways
	*/
	
	/* 
	Time: O(n * amt)
	    - Initializing the dp array takes O(amount) time.
	    - To get the answer, we use two nested loops that 
	        take O(n⋅amount) time.
	
	Space: O(amt), dp array take O(amount) space.
	*/
	public int change(int amount, int[] coins) {
	
	    int[] dp = new int[amount + 1];
	
	    // One way to make amount zero
	    dp[0] = 1;
	
	    // Process one denomination at a time
	    for (int coin : coins) {
	
	        for (int a = coin; a <= amount; a++) {
	
	            // Total ways = Existing ways + Newly discovered ways
	            dp[a] = dp[a] + dp[a - coin];
	        }
	    }
	
	    return dp[amount];
	}

}
