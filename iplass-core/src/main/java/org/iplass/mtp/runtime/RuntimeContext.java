package org.iplass.mtp.runtime;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * <% if (doclang == "ja") {%>
 * 実行時時点で決定する情報を管理するインターフェース
 * <% } else {%>
 * Manages information determined at runtime.
 * <% } %>
 */
public interface RuntimeContext {
	/**
	 * <% if (doclang == "ja") {%>
	 * 言語を取得します。
	 * <p>
	 * 言語は、<code>ja</code> や <code>en</code> などの言語コードを返却します。
	 * </p>
	 * <% } else { %>
	 * Gets the language.
	 * <p>
	 * Returns the language code such as <code>ja</code> or <code>en</code>.
	 * </p>
	 * <% } %>
	 * 
	 * @return <%if (doclang == "ja") {%>言語<% } else { %>the language code<% } %>
	 */
	String getLanguage();

	/**
	 * <% if (doclang == "ja") {%>
	 * 現在日付を取得します。
	 * <% } else { %>
	 * Gets the current local date.
	 * <% } %>
	 * @return <% if (doclang == "ja") {%>現在日付<% } else { %>the current local date<% } %>
	 */
	Date getCurrentLocalDate();

	/**
	 * <% if (doclang == "ja") {%>
	 * 現在時刻を取得します。
	 * <% } else { %>
	 * Gets the current local time.
	 * <% } %>
	 * @return <% if (doclang == "ja") {%>現在時刻<% } else { %>the current local time<% } %>
	 */
	Time getCurrentLocalTime();

	/**
	 * <% if (doclang == "ja") {%>
	 * 現在日時を取得します。
	 * <% } else { %>
	 * Gets the current timestamp.
	 * <% } %>
	 * @return <% if (doclang == "ja") {%>現在日時<% } else { %>the current timestamp<% } %>
	 */
	Timestamp getCurrentTimestamp();
}
