FROM grafana/grafana:12.1.1
USER root
COPY infrastructure/docker/grafana-entrypoint.sh /usr/local/bin/nexusgate-grafana-entrypoint.sh
RUN chmod 0555 /usr/local/bin/nexusgate-grafana-entrypoint.sh
USER grafana
ENTRYPOINT ["/usr/local/bin/nexusgate-grafana-entrypoint.sh"]
