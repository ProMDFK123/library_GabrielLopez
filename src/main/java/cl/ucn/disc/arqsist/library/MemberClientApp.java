/*
 * Copyright (c) 2026. Arquitectura de Sistemas, DISC, UCN, Antofagasta.
 */

package cl.ucn.disc.arqsist.library;

import cl.ucn.disc.arqsist.library.grpc.MemberClient;
import cl.ucn.disc.arqsist.library.grpc.MemberGrpcService;
import cl.ucn.disc.arqsist.library.model.Member;
import cl.ucn.disc.arqsist.library.service.NotFoundException;
import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MemberClientApp {

    private static final Logger log = LoggerFactory.getLogger(MemberClientApp.class);

    public static void main(String[] args) {
        String dbPath = System.getenv().getOrDefault("DB_PATH", "database.db");
        String grpcBindHost = System.getenv().getOrDefault("GRPC_BIND_HOST", "127.0.0.1");
        String grpcTargetHost = System.getenv().getOrDefault("GRPC_TARGET_HOST", "127.0.0.1");
        log.info("startup config: DB_PATH={}, GRPC_BIND_HOST={}, GRPC_TARGET_HOST={}",
                dbPath, grpcBindHost, grpcTargetHost);

        try (MemberClient client = new MemberClient(grpcTargetHost, MemberGrpcService.PORT)) {
            for (Member member : client.findAll()) {
                log.info("member {}: {} <{}>", member.getId(), member.getName(), member.getEmail());
            }
            for (String arg : args) {
                Member member = client.findById(Integer.parseInt(arg));
                log.info("member {}: {} <{}>", member.getId(), member.getName(), member.getEmail());
            }
        } catch (NotFoundException e) {
            log.error("member not found: {}", e.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException e) {
            log.error("invalid argument: {}", e.getMessage());
            System.exit(1);
        } catch (StatusRuntimeException e) {
            log.error("the gRPC call failed: {}", e.getStatus());
            System.exit(1);
        }
    }
}
