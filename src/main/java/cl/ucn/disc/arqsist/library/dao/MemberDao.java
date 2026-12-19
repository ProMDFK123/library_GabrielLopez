/*
 * Copyright (c) 2026. Arquitectura de Sistemas, DISC, UCN, Antofagasta.
 */

package cl.ucn.disc.arqsist.library.dao;

import cl.ucn.disc.arqsist.library.model.Member;
import com.j256.ormlite.field.SqlType;
import com.j256.ormlite.stmt.SelectArg;
import com.j256.ormlite.support.ConnectionSource;

import java.sql.SQLException;
import java.util.List;

public final class MemberDao extends BaseDao<Member> {

    public MemberDao(ConnectionSource connectionSource) {
        super(connectionSource, Member.class);
    }

    public List<Member> findByNameContaining(String query) {
        try {
            SelectArg arg = new SelectArg(SqlType.STRING, query);
            return dao.queryBuilder()
                    .orderBy("id", true)
                    .where()
                    .raw("instr(lower(name), lower(?)) > 0", arg)
                    .query();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}