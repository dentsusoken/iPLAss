package org.iplass.mtp.runtime;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * 実行時時点で決定する情報を管理するインターフェース
 */
public interface RuntimeContext {
	/**
	 * 言語を取得します。
	 * <p>
	 * 言語は、<code>ja</code> や <code>en</code> などの言語コードを返却します。
	 * </p>
	 * 
	 * @return 言語
	 */
	String getLanguage();

	/**
	 * 現在日付を取得します。
	 * @return 現在日付
	 */
	Date getCurrentLocalDate();

	/**
	 * 現在時刻を取得します。
	 * @return 現在時刻
	 */
	Time getCurrentLocalTime();

	/**
	 * 現在日時を取得します。
	 * @return 現在日時
	 */
	Timestamp getCurrentTimestamp();
}
