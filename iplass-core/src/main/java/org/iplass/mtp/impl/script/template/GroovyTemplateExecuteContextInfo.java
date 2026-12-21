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
package org.iplass.mtp.impl.script.template;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import org.iplass.mtp.impl.core.ExecuteContext;
import org.iplass.mtp.util.ExecuteContextInfo;

/**
 * GroovyTemplate用実行情報クラス
 */
class GroovyTemplateExecuteContextInfo implements ExecuteContextInfo {
	static final GroovyTemplateExecuteContextInfo INSTANCE = new GroovyTemplateExecuteContextInfo();

	private GroovyTemplateExecuteContextInfo() {
	}

	@Override
	public String getLanguage() {
		return ExecuteContext.getCurrentContext()
				.getLanguage();
	}

	@Override
	public Date getCurrentLocalDate() {
		return ExecuteContext.getCurrentContext()
				.getCurrentLocalDate();
	}

	@Override
	public Time getCurrentLocalTime() {
		return ExecuteContext.getCurrentContext()
				.getCurrentLocalTime();
	}

	@Override
	public Timestamp getCurrentTimestamp() {
		return ExecuteContext.getCurrentContext()
				.getCurrentTimestamp();
	}
}
