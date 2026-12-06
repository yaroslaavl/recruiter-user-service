package org.yaroslaavl.userservice.service.soap;

import jakarta.xml.bind.JAXBElement;
import jakarta.xml.ws.soap.AddressingFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.configuration.jsse.TLSClientParameters;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.transport.http.HTTPConduit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.yaroslaavl.userservice.gus.IUslugaBIRzewnPubl;
import org.yaroslaavl.userservice.gus.ObjectFactory;
import org.yaroslaavl.userservice.gus.ParametryWyszukiwania;
import org.yaroslaavl.userservice.gus.UslugaBIRzewnPubl;

import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.cert.X509Certificate;

@Slf4j
@Component
@Profile("!local")
public class SoapGusReportClient implements GusReportClient {

    private static final String SERVICE_STATUS = "StatusUslugi";

    @Value("${gus.client_key}")
    private String gusClientKey;

    @Override
    public String findByNip(String nip) {
        UslugaBIRzewnPubl service = new UslugaBIRzewnPubl();
        service.setHandlerResolver(new SoapHandlerResolver());
        IUslugaBIRzewnPubl port = service.getE3(new AddressingFeature());

        disableSslVerificationForCxf(port);

        String result = port.getValue(SERVICE_STATUS);
        if (SoapMessageHandler.sessionCookie.isEmpty() || !"1".equals(result)) {
            String sid = port.zaloguj(gusClientKey);
            SoapMessageHandler.sessionCookie = sid;
        }

        ObjectFactory objectFactory = new ObjectFactory();
        JAXBElement<String> nipParam = objectFactory.createParametryWyszukiwaniaNip(nip);
        ParametryWyszukiwania searchParameters = new ParametryWyszukiwania();
        searchParameters.setNip(nipParam);

        return port.daneSzukajPodmioty(searchParameters);
    }

    private void disableSslVerificationForCxf(IUslugaBIRzewnPubl port) {
        try {
            Client client = ClientProxy.getClient(port);
            HTTPConduit conduit = (HTTPConduit) client.getConduit();

            TLSClientParameters tlsParams = new TLSClientParameters();
            tlsParams.setDisableCNCheck(true);
            tlsParams.setTrustManagers(new TrustManager[] {
                    new X509TrustManager() {
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                        public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                        public X509Certificate[] getAcceptedIssuers() { return null; }
                    }
            });
            conduit.setTlsClientParameters(tlsParams);
        } catch (Exception e) {
            log.warn("Failed to disable SSL verification for CXF: {}", e.getMessage(), e);
        }
    }
}
