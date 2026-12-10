/*
 * Copyright (C) 2011 DENTSU SOKEN INC. All Rights Reserved.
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

package org.iplass.mtp.web.actionmapping.definition.result;

/**
 * 実行結果として、ストリーム（バイナリデータ、文字列データ）を出力するResult定義です。
 *
 * @author K.Higuchi
 *
 */
public class StreamResultDefinition extends ResultDefinition {

	private static final long serialVersionUID = -2481952719267699944L;

	private String inputStreamAttributeName;
	private String contentTypeAttributeName = "contentType";
	private String contentLengthAttributeName = "contentLength";

	/** ContentDisposition設定フラグ */
	private boolean useContentDisposition = true;
	/** ContentDisposition Type(ContentDisposition設定時) */
	private ContentDispositionType contentDispositionType;
	/** ファイル名設定用Attribute名(ContentDisposition設定時) */
	private String fileNameAttributeName = "fileName";
	/** rangeヘッダ対応するか否か */
	private boolean acceptRanges;
	/** カスタマイズされたCSPヘッダーを利用するか否か */
	private boolean useCustomContentSecurityPolicy;

	/**
	 *
	 * @see #setAcceptRanges(boolean)
	 * @return
	 */
	public boolean isAcceptRanges() {
		return acceptRanges;
	}

	/**
	 * 当該のレスポンスでRangeヘッダによる分割コンテンツを可能とするか否かを設定。
	 * Range対応する場合は、同一リクエストパラメータで同一の結果（コンテンツデータ）が返却されることが前提（参照透過性が必要）。
	 * また、出力対象のコンテンツデータのサイズが既知（ストリーム対象のデータが、BinaryReference、byte[]もしくは、InputStreamかつrequestに"contentLength"のキー名でlongでサイズ指定されていること）であること。
	 *
	 * @param acceptRanges
	 */
	public void setAcceptRanges(boolean acceptRanges) {
		this.acceptRanges = acceptRanges;
	}

	/**
	 * @return inputStreamAttributeName
	 */
	public String getInputStreamAttributeName() {
		return inputStreamAttributeName;
	}

	/**
	 * @param inputStreamAttributeName セットする inputStreamAttributeName
	 */
	public void setInputStreamAttributeName(String inputStreamAttributeName) {
		this.inputStreamAttributeName = inputStreamAttributeName;
	}

	/**
	 * @return contentTypeAttributeName
	 */
	public String getContentTypeAttributeName() {
		return contentTypeAttributeName;
	}

	/**
	 * @param contentTypeAttributeName セットする contentTypeAttributeName
	 */
	public void setContentTypeAttributeName(String contentTypeAttributeName) {
		this.contentTypeAttributeName = contentTypeAttributeName;
	}

	/**
	 * @return contentLengthAttributeName
	 */
	public String getContentLengthAttributeName() {
		return contentLengthAttributeName;
	}

	/**
	 * @param contentLengthAttributeName セットする contentLengthAttributeName
	 */
	public void setContentLengthAttributeName(String contentLengthAttributeName) {
		this.contentLengthAttributeName = contentLengthAttributeName;
	}

	/**
	 * @return useContentDisposition
	 */
	public boolean isUseContentDisposition() {
		return useContentDisposition;
	}

	/**
	 * @param useContentDisposition セットする useContentDisposition
	 */
	public void setUseContentDisposition(boolean useContentDisposition) {
		this.useContentDisposition = useContentDisposition;
	}

	/**
	 * @return contentDispositionType
	 */
	public ContentDispositionType getContentDispositionType() {
		return contentDispositionType;
	}

	/**
	 * @param contentDispositionType セットする contentDispositionType
	 */
	public void setContentDispositionType(ContentDispositionType contentDispositionType) {
		this.contentDispositionType = contentDispositionType;
	}

	/**
	 * @return fileNameAttributeName
	 */
	public String getFileNameAttributeName() {
		return fileNameAttributeName;
	}

	/**
	 * @param fileNameAttributeName セットする fileNameAttributeName
	 */
	public void setFileNameAttributeName(String fileNameAttributeName) {
		this.fileNameAttributeName = fileNameAttributeName;
	}

	/**
	 * <% if (doclang == "ja") {%>
	 * カスタマイズされたCSPヘッダーを利用するか否かを取得します。
	 * <p>
	 * 設定値の動作は {@link #setUseCustomContentSecurityPolicy(boolean)} の説明を参照してください。
	 * </p>
	 * <% } else { %>
	 * Get whether to use a customized CSP header or not.
	 * <p>
	 * See the description of {@link #setUseCustomContentSecurityPolicy(boolean)} for the behavior of the setting value.
	 * </p>
	 * <% } %>
	 * @return <% if (doclang == "ja") {%>カスタマイズされたセキュリティヘッダーを利用するか否か<% } else { %>Whether to use a customized security header or not<% } %>
	 */
	public boolean isUseCustomContentSecurityPolicy() {
		return useCustomContentSecurityPolicy;
	}

	/**
	 * <% if (doclang == "ja") {%>
	 * カスタマイズされたCSPヘッダーを利用するか否かを設定します。
	 * <p>
	 * true の場合、フレームワークは既定の Content-Security-Policy ヘッダーを付与しません。<br>
	 * コマンドが CSP ヘッダーを設定している場合は、そのポリシーが適用されます。<br>
	 * false の場合、既定CSPヘッダーの付与対象となります。実際に付与されるかは、実行時の設定およびレスポンスのContent-Typeに依存します。<br>
	 * コマンドが独自の CSP ヘッダーを設定している場合、既定 CSP はそのヘッダーを置き換えずに追加され、両方のポリシーが適用されます。<br>
	 * 既定値は false です。
	 * </p>
	 * <p>
	 * true の場合、コマンドが CSP を設定しなければ、フレームワークによる CSP の付与はありません。<br>
	 * アップロードファイルなど信頼できない内容を返す場合は、コマンドで適切な CSP（sandbox など）を設定してください。
	 * </p>
	 * <% } else { %>
	 * Set whether to use a customized CSP header or not.
	 * <p>
	 * If true, the framework will not add the default Content-Security-Policy header.<
	 * br>
	 * If the command has set a CSP header, that policy will be applied.<br>
	 * If false, it will be subject to the default CSP header. Whether it is actually added depends on the settings at runtime and the Content-Type of the response.<br>
	 * If the command has set its own CSP header, the default CSP will be added without replacing that header, and both policies will be applied.<br>
	 * The default value is false.
	 * </p>
	 * <p>
	 * If true, if the command does not set a CSP, the framework will not add a CSP. If you are returning untrusted content such as uploaded files, please set an appropriate CSP (such as sandbox) in the command.
	 * </p>
	 * <% } %>
	 *
	 * @param useCustomContentSecurityPolicy <% if (doclang == "ja") {%>カスタマイズされたCSPヘッダーを利用する場合は true を設定する<% } else { %>Set true to use a customized CSP header<% } %>
	 */
	public void setUseCustomContentSecurityPolicy(boolean useCustomContentSecurityPolicy) {
		this.useCustomContentSecurityPolicy = useCustomContentSecurityPolicy;
	}

	@Override
	public String summaryInfo() {
		return "stream attribute = " + inputStreamAttributeName;
	}
}
