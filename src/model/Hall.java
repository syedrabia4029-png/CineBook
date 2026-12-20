/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.InvalidInputException;

// Implemented by: [Zohaib Hassan Memon] (Roll No: [26SP-051-CS])
// A cinema hall: its name and the shape of its seat map.
public class Hall {
    private final String name;
    private final int rows;
    private final int columns;
    private final int vipRows;     // the first rows (A, B, ...) are VIP

    public Hall(String name, int rows, int columns, int vipRows) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Hall name cannot be empty.");
        }
        if (rows < 1 || rows > 26 || columns < 1 || columns > 20) {
            throw new InvalidInputException("Hall size is not valid.");
        }
        if (vipRows < 0 || vipRows > rows) {
            throw new InvalidInputException("VIP rows must be 0 to " + rows);
        }
        this.name = name.trim();
        this.rows = rows;
        this.columns = columns;
        this.vipRows = vipRows;
    }

    public String getName() { return name; }
    public int getRows() { return rows; }
    public int getColumns() { return columns; }
    public int getVipRows() { return vipRows; }
    public int getCapacity() { return rows * columns; }
}

