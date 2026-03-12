package com.github.izerui.devops.handler;

import com.github.izerui.devops.context.RequestContext;
import lombok.extern.slf4j.Slf4j;

import java.io.Closeable;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class HandlerChain implements Closeable {

    private List<IHandler> handlers = new ArrayList<>();
    private StringWriter stringWriter = new StringWriter();
    private PrintWriter printWriter = new PrintWriter(stringWriter);
    private int index = 0;

    public HandlerChain addHandler(IHandler handler) {
        handlers.add(handler);
        return this;
    }

    public final void doProcess(RequestContext request) throws Exception {
        if (index == handlers.size()) {
            return;
        }
        IHandler next = handlers.get(index);
        index++;
        try {
            if (next.isSupported(request)) {
                next.doProcess(request, this);
            } else {
                this.doProcess(request);
            }
        } catch (Exception ex) {
            if (next.skipException()) {
                log.warn(ex.getMessage());
            } else {
                throw ex;
            }
        }

    }

    public void println(String line) {
        printWriter.println(line);
    }

    public void println(Exception e) {
        e.printStackTrace(printWriter);
    }

    public String getText() {
        return stringWriter.toString();
    }

    @Override
    public void close() throws IOException {
        printWriter.close();
        stringWriter.close();
    }
}
