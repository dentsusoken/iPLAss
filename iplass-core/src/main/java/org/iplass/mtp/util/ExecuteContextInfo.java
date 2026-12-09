/*
 * Copyright (C) 2026 DENTSU SOKEN INC. All Rights Reserved.
 *
 * Unless you have purchased a commercial license,
 * the following license terms apply:
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.iplass.mtp.util;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * <% if (doclang == "ja") {%>
 * 現在の実行コンテキストの情報（言語、日時）を参照するためのインタフェースです。
 * <% } else {%>
 * An interface for referring to information of the current execution context, such as the language and the current date and time.
 * <% } %>
 */
public interface ExecuteContextInfo {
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
	 *
	 * @see {@link DateUtil#getCurrentDate()}
	 * @return <% if (doclang == "ja") {%>現在日付<% } else { %>the current local date<% } %>
	 */
	Date getCurrentLocalDate();

	/**
	 * <% if (doclang == "ja") {%>
	 * 現在時刻を取得します。
	 * <% } else { %>
	 * Gets the current local time.
	 * <% } %>
	 *
	 * @see {@link DateUtil#getCurrentTime()}
	 * @return <% if (doclang == "ja") {%>現在時刻<% } else { %>the current local time<% } %>
	 */
	Time getCurrentLocalTime();

	/**
	 * <% if (doclang == "ja") {%>
	 * 現在日時を取得します。
	 * <% } else { %>
	 * Gets the current timestamp.
	 * <% } %>
	 *
	 * @see {@link DateUtil#getCurrentTimestamp()}
	 * @return <% if (doclang == "ja") {%>現在日時<% } else { %>the current timestamp<% } %>
	 */
	Timestamp getCurrentTimestamp();
}
