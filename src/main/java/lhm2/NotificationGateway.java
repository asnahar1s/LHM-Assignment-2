/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package lhm2;

/** Implementor side of the Bridge pattern: how a notification is delivered. */
public interface NotificationGateway {
    /** Tries to deliver the notification; returns true if the attempt succeeded. */
    boolean deliver(Notification n);
}
