package com.utilities;

public class CommonUtils {

	private static CommonUtils commonUtilsInstance = null;

	public static CommonUtils getInstance() {

		if (commonUtilsInstance == null) {
			commonUtilsInstance = new CommonUtils();
		}
		return commonUtilsInstance;

	}

}