package io.floci.testcontainers.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The HTTPS readiness probe uses the JVM's default trust: an untrusted certificate still proves the listener is up,
 * while a connection cut off before the certificate arrives does not.
 */
class TlsHandshakeProbeTest {

    private static final char[] PASSWORD = "changeit".toCharArray();

    @Test
    void shouldCountUntrustedCertificateAsListenerUp(@TempDir Path dir) throws Exception {
        SSLContext context = serverContext(dir);
        try (SSLServerSocket server = (SSLServerSocket) context.getServerSocketFactory()
                .createServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread acceptor = new Thread(() -> {
                try (SSLSocket socket = (SSLSocket) server.accept()) {
                    socket.startHandshake();
                } catch (IOException ignored) {
                    // the client aborts the handshake after rejecting the certificate
                }
            });
            acceptor.start();

            assertThat(AbstractFlociContainer.completesTlsHandshake("localhost", server.getLocalPort())).isTrue();
            acceptor.join(5_000);
        }
    }

    @Test
    void shouldNotCountConnectionClosedMidHandshake() throws Exception {
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread acceptor = new Thread(() -> {
                try (Socket socket = server.accept()) {
                    socket.getInputStream().read();
                } catch (IOException ignored) {
                    // closed on purpose
                }
            });
            acceptor.start();

            assertThatThrownBy(() -> AbstractFlociContainer.completesTlsHandshake("localhost", server.getLocalPort()))
                    .isInstanceOf(IOException.class);
            acceptor.join(5_000);
        }
    }

    @Test
    void shouldNotCountRefusedConnection() throws Exception {
        int port;
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            port = server.getLocalPort();
        }

        assertThatThrownBy(() -> AbstractFlociContainer.completesTlsHandshake("localhost", port))
                .isInstanceOf(IOException.class);
    }

    /** A server context with a fresh self-signed certificate, generated with the JDK's keytool. */
    private static SSLContext serverContext(Path dir) throws Exception {
        Path keystore = dir.resolve("server.p12");
        Process keytool = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "keytool").toString(),
                "-genkeypair", "-alias", "server", "-keyalg", "EC", "-dname", "CN=localhost", "-validity", "1",
                "-storetype", "PKCS12", "-keystore", keystore.toString(),
                "-storepass", new String(PASSWORD), "-keypass", new String(PASSWORD))
                .redirectErrorStream(true)
                .start();
        keytool.getInputStream().transferTo(java.io.OutputStream.nullOutputStream());
        assertThat(keytool.waitFor(30, TimeUnit.SECONDS)).isTrue();
        assertThat(keytool.exitValue()).isZero();

        KeyStore store = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(keystore)) {
            store.load(in, PASSWORD);
        }
        KeyManagerFactory keyManagers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagers.init(store, PASSWORD);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(keyManagers.getKeyManagers(), null, null);
        return context;
    }
}
