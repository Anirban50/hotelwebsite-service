Local development
-----------------
Set DB_USERNAME and DB_PASSWORD in your shell. If MySQL is on the VPS and
bound to 127.0.0.1:3306, create an SSH tunnel with a non-root SSH account:

    ssh -L 3307:127.0.0.1:3306 <ssh-user>@<vps-address>

Then start the Spring Boot application. The local datasource default uses
127.0.0.1:3307 and the local CORS default allows http://localhost:5173.

VPS deployment
--------------
The service is deployed with Docker Compose and Caddy. Caddy serves
https://api.chandrodayaguesthouse.com and proxies to the Spring Boot service
on port 8080. Docker host networking lets the app use MySQL on the VPS at
127.0.0.1:3306 without exposing the database port.

Before deploying:
1. Rotate any VPS password shared in chat and use SSH key authentication.
   Do not add a private key or database password to this repository.
2. Point the DNS A record api.chandrodayaguesthouse.com at the VPS public IP.
   Allow inbound SSH, HTTP (80), and HTTPS (443); do not expose MySQL or 8080.
3. Install Docker Engine and the Docker Compose plugin on the VPS using the
   instructions for its Linux distribution:
   https://docs.docker.com/engine/install/
4. On your computer, generate a dedicated Actions SSH key:

       ssh-keygen -t ed25519 -C "hotelwebsite deploy" -f "$HOME/.ssh/hotel-vps-deploy"

   Leave the passphrase blank so Actions can use the key non-interactively.
   In the Hostinger console, create a deploy user and install only the
   contents of hotel-vps-deploy.pub in that user's authorized_keys. For
   example, as root on the VPS:

       adduser --disabled-password --gecos "" deploy
       usermod -aG docker deploy
       install -d -m 700 -o deploy -g deploy /home/deploy/.ssh
       cat > /home/deploy/.ssh/authorized_keys <<'KEY'
       PASTE THE CONTENTS OF hotel-vps-deploy.pub HERE
       KEY
       chown deploy:deploy /home/deploy/.ssh/authorized_keys
       chmod 600 /home/deploy/.ssh/authorized_keys
       install -d -o deploy -g deploy /opt/hotelwebsite-service

   Keep hotel-vps-deploy private; it will be stored only as a GitHub Actions
   secret. Membership in the docker group grants root-equivalent access.
5. In the Hostinger console, create /opt/hotelwebsite-service/.env with:

       SPRING_DATASOURCE_URL=jdbc:mysql://127.0.0.1:3306/chandrodayaguest?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
       DB_USERNAME=<mysql-user>
       DB_PASSWORD=<mysql-password>
       APP_CORS_ALLOWED_ORIGINS=https://www.chandrodayaguesthouse.com

   Use credentials authorized for the existing MySQL database and run
   chmod 600 /opt/hotelwebsite-service/.env. Do not put these credentials in
   GitHub or this repository. Leave MySQL bound to localhost.
6. In GitHub repository Settings > Secrets and variables > Actions, add:
   VPS_HOST, VPS_USER, VPS_SSH_PRIVATE_KEY, and VPS_KNOWN_HOSTS. Set
   VPS_SSH_PRIVATE_KEY to the contents of hotel-vps-deploy (never the .pub
   file). VPS_PORT is optional (defaults to 22). Get the host key with
   ssh-keyscan -p 22 -t ed25519 -H <vps-address>, compare its fingerprint
   with `ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub` in the Hostinger
   console, then store the verified scan output as VPS_KNOWN_HOSTS.
7. Push to the developer branch or run the Deploy service workflow manually.
   Set the frontend's API base URL to https://api.chandrodayaguesthouse.com.

To check the deployment on the VPS:

    cd /opt/hotelwebsite-service
    docker compose ps
    docker compose logs --tail=100 app caddy
