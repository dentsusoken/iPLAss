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
package org.iplass.mtp.impl.util;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.iplass.mtp.spi.Config;
import org.iplass.mtp.spi.Service;
import org.iplass.mtp.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * セキュリティヘッダー処理クラス
 * <p>
 * セキュリティヘッダー設定が有効な場合に、レスポンスへセキュリティヘッダーを設定する。<br>
 * コンテンツタイプの除外設定または呼び出し元の指定に該当しない場合は、設定されたContent-Security-Policyヘッダーを追加し、<br>
 * X-Content-Type-Optionsヘッダーには{@code nosniff}を設定する。<br>
 * </p>
 */
public class SecurityHeaderProcessor {
	/** Content-Security-Policy ヘッダーのデフォルト値 */
	private static final String DEFAULT_CONTENT_SECURITY_POLICY = "sandbox; default-src 'none'; style-src 'unsafe-inline'";
	/** X-Content-Type-Options ヘッダー値 */
	private static final String NOSNIFF = "nosniff";
	/** Content-Security-Policy ヘッダー名 */
	private static final String CONTENT_SECURITY_POLICY = "Content-Security-Policy";
	/** X-Content-Type-Options ヘッダー名 */
	private static final String X_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
	/** CSPディレクティブ内にsandboxが存在するか確認するパターン */
	private static final Pattern SANDBOX_DIRECTIVE_PATTERN = Pattern.compile("(?:^|[;,])\\s*sandbox(?:\\s|;|,|$)", Pattern.CASE_INSENSITIVE);
	/** CSPの設定対象から除外するコンテンツタイプを設定するServiceのプロパティ名 */
	private static final String EXCLUDED_CONTENT_TYPES_PROPERTY = "contentSecurityPolicyExcludedContentTypes";

	private static final Logger LOG = LoggerFactory.getLogger(SecurityHeaderProcessor.class);

	private final boolean enableSecurityHeaders;
	private final String defaultContentSecurityPolicy;
	private final Set<String> excludedContentTypes;

	/**
	 * コンストラクタ
	 *
	 * <h3>enableSecurityHeaders</h3>
	 * <p>
	 * true に設定した場合に、セキュリティヘッダーの設定が有効になります。<br>
	 * 設定されるヘッダーは、{@link SecurityHeaderProcessor} を確認してください。<br>
	 * false に設定した場合は、セキュリティヘッダーの設定は行われません。
	 * </p>
	 *
	 * <h3>defaultContentSecurityPolicy</h3>
	 * <p>
	 * 設定されるContent-Security-Policyヘッダーのデフォルト値です。<br>
	 * 前後の空白を除き、改行を含む連続した空白は1つの空白にまとめて保持します。<br>
	 * 設定されない場合は、<code>sandbox; default-src 'none'; style-src 'unsafe-inline'</code> が設定されます。
	 * </p>
	 *
	 * <h3>excludedContentTypes</h3>
	 * <p>
	 * 設定されたコンテンツタイプは、Content-Security-Policyの設定対象から除外されます。<br>
	 * X-Content-Type-Optionsヘッダーは、除外設定に関わらず無条件で設定されます。<br>
	 * 設定されたコンテンツタイプは、パラメータを除き、小文字に変換したMIME Typeで保持します。<br>
	 * 未設定の場合は空のセットが設定されます。
	 * </p>
	 *
	 * @param enableSecurityHeaders セキュリティヘッダー設定を有効にするかどうか
	 * @param defaultContentSecurityPolicy Content-Security-Policy ヘッダーのデフォルト値
	 * @param excludedContentTypes 除外するコンテンツタイプのリスト
	 */
	public SecurityHeaderProcessor(boolean enableSecurityHeaders, String defaultContentSecurityPolicy, List<String> excludedContentTypes) {
		this.enableSecurityHeaders = enableSecurityHeaders;
		this.defaultContentSecurityPolicy = defaultContentSecurityPolicy != null ? defaultContentSecurityPolicy.strip()
				.replaceAll("\\s+", " ")
				: DEFAULT_CONTENT_SECURITY_POLICY;
		this.excludedContentTypes = Stream.ofNullable(excludedContentTypes)
				.flatMap(List::stream)
				.filter(StringUtil::isNotBlank)
				.map(SecurityHeaderProcessor::toMimeType)
				.collect(Collectors.toUnmodifiableSet());
	}

	/**
	 * Serviceの設定値からインスタンスを生成する
	 * <p>
	 * 除外するコンテンツタイプは、Serviceの <code>contentSecurityPolicyExcludedContentTypes</code> プロパティから取得します。<br>
	 * 生成後に {@link #checkContentSecurityPolicy(Class, String)} で設定値を検査します。
	 * </p>
	 *
	 * @param config Serviceの設定
	 * @param serviceClass 設定を行っているServiceクラス
	 * @param enableProperty セキュリティヘッダー設定を有効にするかどうかのプロパティ名。未設定の場合は有効
	 * @param contentSecurityPolicyProperty Content-Security-Policy ヘッダーのデフォルト値のプロパティ名
	 * @return 生成したインスタンス
	 */
	public static SecurityHeaderProcessor create(Config config, Class<? extends Service> serviceClass, String enableProperty,
			String contentSecurityPolicyProperty) {
		var processor = new SecurityHeaderProcessor(
				config.getValue(enableProperty, Boolean.class, true),
				config.getValue(contentSecurityPolicyProperty, String.class),
				config.getValues(EXCLUDED_CONTENT_TYPES_PROPERTY, String.class));
		processor.checkContentSecurityPolicy(serviceClass, contentSecurityPolicyProperty);
		return processor;
	}

	/**
	 * セキュリティヘッダーを設定する
	 *
	 * <h3>設定するヘッダー</h3>
	 * <ul>
	 * <li>Content-Security-Policy： 設定が有効な場合のみ</li>
	 * <li>X-Content-Type-Options： 無条件設定</li>
	 * </ul>
	 *
	 * @param contentType レスポンスのコンテンツタイプ
	 * @param skipDefaultCsp デフォルトのContent-Security-Policyヘッダーを設定しない場合はtrue
	 * @param setHeader ヘッダーを設定する BiConsumer
	 * @param addHeader ヘッダーを追加する BiConsumer
	 */
	public void setSecurityHeaders(String contentType, boolean skipDefaultCsp, BiConsumer<String, String> setHeader,
			BiConsumer<String, String> addHeader) {
		if (!enableSecurityHeaders) {
			return;
		}

		if (!(skipDefaultCsp || (contentType != null && excludedContentTypes.contains(toMimeType(contentType))))) {
			addHeader.accept(CONTENT_SECURITY_POLICY, defaultContentSecurityPolicy);
		}

		setHeader.accept(X_CONTENT_TYPE_OPTIONS, NOSNIFF);
	}

	/**
	 * Content-Security-Policy の値をチェックする
	 * <p>
	 * Service-Config の初期化時に設定された値を検査するために利用することを想定しています。<br>
	 * 検査対象の値が空・空白もしくは<code>sandbox</code>ディレクティブが含まれない場合に警告ログを出力します。
	 * </p>
	 * @param clazz 設定を行っているServiceクラス
	 * @param propertyName Serviceで設定を行っているプロパティ名
	 */
	public void checkContentSecurityPolicy(Class<?> clazz, String propertyName) {
		if (!enableSecurityHeaders) {
			return;
		}

		if (!SANDBOX_DIRECTIVE_PATTERN.matcher(defaultContentSecurityPolicy)
				.find()) {
			LOG.warn(
					"The Content-Security-Policy setting for the `{}` property of the `{}` class is either not configured or does not contain the `sandbox` setting. (Configuration value: '{}')",
					propertyName, clazz.getSimpleName(), defaultContentSecurityPolicy);
		}
	}

	/**
	 * コンテンツタイプのパラメータを除いた小文字のMIME Typeを返す
	 * <p>
	 * 例： text/html; charset=UTF-8 → text/html
	 * </p>
	 * @param contentType コンテンツタイプ
	 * @return パラメータを除いた小文字のMIME Type
	 */
	private static String toMimeType(String contentType) {
		return contentType.split(";", 2)[0].strip()
				.toLowerCase(Locale.ROOT);
	}
}
