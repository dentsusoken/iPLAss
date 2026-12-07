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
package org.iplass.mtp.impl.script.template;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import org.iplass.mtp.impl.core.ExecuteContext;
import org.iplass.mtp.runtime.RuntimeContext;

/**
 * GroovyTemplate用実行情報クラス
 * <p>
 * 各メソッドはコンストラクタ引数で渡された {@link ExecuteContext} に処理を委譲する。
 * </p>
 */
class GroovyTemplateRuntimeContext implements RuntimeContext {
	private final ExecuteContext context;

	/**
	 * コンストラクタ
	 * @param context {@link ExecuteContext}インスタンス
	 */
	GroovyTemplateRuntimeContext(ExecuteContext context) {
		this.context = context;
	}

	@Override
	public String getLanguage() {
		return context.getLanguage();
	}

	@Override
	public Date getCurrentLocalDate() {
		return context.getCurrentLocalDate();
	}

	@Override
	public Time getCurrentLocalTime() {
		return context.getCurrentLocalTime();
	}

	@Override
	public Timestamp getCurrentTimestamp() {
		return context.getCurrentTimestamp();
	}
}
