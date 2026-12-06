#ifndef SOCKET_H
#define SOCKET_H

#include "import.h"



#define SOCKET_NAME "\0somethingf"
#define BACKLOG 8
int sock, clientD;
sockaddr_un addr_server;
char socket_name[108];

/* True only while a game-side client is attached. The draw loop must never
   touch clientD before the first accept() - fd 0-2 are stdin/out/err, and
   writing/closing them (or a stale reused fd) crashes the process and can
   take down the graphics stack. */
volatile int g_connected = 0;

int Create()
{
	int isCreated = (sock = socket(AF_UNIX, SOCK_STREAM, 0)) >= 0;
	return isCreated;
}

/* Close only the game-side connection (server socket stays up for a
   reconnect, e.g. when the game restarts). Idempotent. */
void CloseClient()
{
	if (clientD > 2)
		close(clientD);
	clientD = 0;
}

void Close()
{
	g_connected = 0;
	CloseClient();
	if (sock > 2)
		close(sock);
	sock = 0;
}

int Accept()
{
	if ((clientD = accept(sock, nullptr, nullptr)) < 0)
	{
		Close();
		return 0;
	}
	return 1;
}

int Bind()
{
	memset(socket_name, 0, sizeof(socket_name));
	memcpy(&socket_name[0], "\0", 1);
	strcpy(&socket_name[1], SOCKET_NAME);

	memset(&addr_server, 0, sizeof(addr_server));
	addr_server.sun_family = AF_UNIX;	// Unix Domain instead of AF_INET IP
										// domain
	strncpy(addr_server.sun_path, socket_name, sizeof(addr_server.sun_path) - 1);	// 108 
																					// char 
																					// max
	int amit = bind(sock, (struct sockaddr *)&addr_server, sizeof(addr_server));
	if (amit < 0)
	{
		Close();
		return 0;
	}
	return 1;
}

int Listen()
{
	if (listen(sock, BACKLOG) < 0)
	{
		Close();
		return 0;
	}
	return 1;
}

int sendData(void *inData, size_t size)
{
	char *buffer = (char *)inData;
	int numSent = 0;

	while (size)
	{
		if (clientD <= 2)
			return 0; // no game client attached; never touch stdin/out/err
		do
		{
			numSent = write(clientD, buffer, size);
		}
		while (numSent == -1 && EINTR == errno);

		if (numSent <= 0)
		{
			g_connected = 0;
			CloseClient();
			break;
		}

		size -= numSent;
		buffer += numSent;
	}
	return numSent;
}

int send(void *inData, size_t size)
{
	uint32_t length = htonl(size);
	if (sendData(&length, sizeof(uint32_t)) <= 0)
	{
		return 0;
	}
	return sendData(inData, size) > 0;
}

int recvData(void *outData, size_t size)
{
	char *buffer = (char *)outData;
	int numReceived = 0;

	while (size)
	{
		if (clientD <= 2)
			return 0; // no game client attached; never touch stdin/out/err
		do
		{
			numReceived = read(clientD, buffer, size);
		}
		while (numReceived == -1 && EINTR == errno);

		if (numReceived <= 0)
		{
			g_connected = 0;
			CloseClient();
			break;
		}

		size -= numReceived;
		buffer += numReceived;
	}
	return numReceived;
}

size_t receive(void *outData)
{
	uint32_t length = 0;
	int code = recvData(&length, sizeof(uint32_t));
	if (code > 0)
	{
		length = ntohl(length);
		recvData(outData, static_cast < size_t > (length));
	}
	return length;
}


#endif // SOCKET_H